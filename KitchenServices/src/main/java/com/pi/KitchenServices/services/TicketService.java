package com.pi.KitchenServices.services;

import com.pi.KitchenServices.entities.LineItems;
import com.pi.KitchenServices.entities.Ticket;
import com.pi.KitchenServices.entities.TicketState;
import com.pi.KitchenServices.config.KafkaTopicConfig;
import com.pi.KitchenServices.messages.OrderCreatedEventMessage;
import com.pi.KitchenServices.messages.OrderLineItemMessage;
import com.pi.KitchenServices.messages.TicketCreatedEventMessage;
import com.pi.KitchenServices.repositories.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    // Calcul des temps (minutes) : 10 min de base + 2 min par menu commandé
    public static final int PREPARATION_BASE = 10;
    public static final int PREPARATION_PAR_MENU = 2;
    // Temps de livraison une fois le menu récupéré par le courtier
    public static final int TEMPS_LIVRAISON = 15;

    private final TicketRepository ticketRepository;
    private final KafkaTemplate<String, TicketCreatedEventMessage> kafkaTemplate;

    public TicketService(TicketRepository ticketRepository,
                         KafkaTemplate<String, TicketCreatedEventMessage> kafkaTemplate) {
        this.ticketRepository = ticketRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    // OrderCreatedEvent reçu (topic order-created) :
    //  1. création du Ticket et de ses LineItems
    //  2. calcul de preparingTime et pickedUpTime -> le ticket est directement "accepted"
    //  3. publication de TicketCreatedEvent dans ticket-events (lu par Order)
    public Ticket createTicketFromOrder(OrderCreatedEventMessage event) {
        // Si la commande a déjà un ticket (commande révisée ou message relu), on le met à jour
        Ticket ticket = ticketRepository.findByOrderId(event.getOrderId()).orElse(null);
        if (ticket != null && ticket.getState() != TicketState.accepted) {
            log.info("Ticket {} de la commande {} déjà à l'état {}, événement ignoré",
                    ticket.getId(), event.getOrderId(), ticket.getState());
            return ticket;
        }
        if (ticket == null) {
            ticket = new Ticket();
            ticket.setOrderId(event.getOrderId());
        }
        ticket.setRestaurantId(event.getRestaurantId());
        ticket.getLineItems().clear();

        int nombreMenus = 0;
        if (event.getOrderLineItems() != null) {
            for (OrderLineItemMessage line : event.getOrderLineItems()) {
                LineItems item = new LineItems();
                item.setIdMenu(line.getIdMenu());
                item.setQuantite(line.getQuantite());
                ticket.addLineItem(item);
                nombreMenus += (line.getQuantite() != null ? line.getQuantite() : 0);
            }
        }

        ticket.setPreparingTime(PREPARATION_BASE + PREPARATION_PAR_MENU * nombreMenus);
        ticket.setPickedUpTime(TEMPS_LIVRAISON);
        ticket.setState(TicketState.accepted);
        Ticket saved = ticketRepository.save(ticket);

        log.info("Ticket {} créé pour la commande {} (restaurant {}) : préparation {} min, livraison {} min",
                saved.getId(), saved.getOrderId(), saved.getRestaurantId(),
                saved.getPreparingTime(), saved.getPickedUpTime());
        sendTicketCreated(saved);
        return saved;
    }

    // Publication APRÈS le commit : Order ne doit pas recevoir l'événement d'un ticket non enregistré
    private void sendTicketCreated(Ticket ticket) {
        TicketCreatedEventMessage event = new TicketCreatedEventMessage(
                ticket.getOrderId(), ticket.getId(), ticket.getPreparingTime(), ticket.getPickedUpTime());

        Runnable envoi = () -> {
            kafkaTemplate.send(KafkaTopicConfig.TICKET_EVENTS_TOPIC, String.valueOf(event.getOrderId()), event);
            log.info("TicketCreatedEvent (ticket {}, commande {}) envoyé dans {}",
                    event.getTicketId(), event.getOrderId(), KafkaTopicConfig.TICKET_EVENTS_TOPIC);
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoi.run();
                }
            });
        } else {
            envoi.run();
        }
    }

    // GET /tickets/count : nombre de tickets d'un restaurant dans un état donné
    @Transactional(readOnly = true)
    public long countTickets(Long restaurantId, TicketState state) {
        return ticketRepository.countByRestaurantIdAndState(restaurantId, state);
    }

    // createTicket : le restaurant crée un ticket avec les menus commandés
    public Ticket createTicket(Ticket request) {
        Ticket ticket = new Ticket();
        ticket.setRestaurantId(request.getRestaurantId());
        ticket.setState(TicketState.created);

        if (request.getLineItems() != null) {
            for (LineItems item : request.getLineItems()) {
                ticket.addLineItem(copyLineItem(item));
            }
        }
        return ticketRepository.save(ticket);
    }

    // acceptTicket : fixe le temps de préparation et de livraison
    public Ticket acceptTicket(Long id, Ticket request) {
        Ticket ticket = getTicket(id);
        checkState(ticket, TicketState.created);

        if (request.getPreparingTime() == null || request.getPickedUpTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "preparingTime et pickedUpTime sont obligatoires");
        }
        ticket.setPreparingTime(request.getPreparingTime());
        ticket.setPickedUpTime(request.getPickedUpTime());
        ticket.setState(TicketState.accepted);
        return ticketRepository.save(ticket);
    }

    // preparingTicket : le cuisinier commence la préparation
    public Ticket preparingTicket(Long id) {
        Ticket ticket = getTicket(id);
        checkState(ticket, TicketState.accepted);
        ticket.setState(TicketState.preparing);
        return ticketRepository.save(ticket);
    }

    // readyTicket : la commande est prête
    public Ticket readyTicket(Long id) {
        Ticket ticket = getTicket(id);
        checkState(ticket, TicketState.preparing);
        ticket.setState(TicketState.ready);
        return ticketRepository.save(ticket);
    }

    // pickedUpTicket : le courtier récupère la commande
    public Ticket pickedUpTicket(Long id) {
        Ticket ticket = getTicket(id);
        checkState(ticket, TicketState.ready);
        ticket.setState(TicketState.pickedUp);
        return ticketRepository.save(ticket);
    }

    // cancelTicket : annulation (impossible une fois prêt ou récupéré)
    public Ticket cancelTicket(Long id) {
        Ticket ticket = getTicket(id);
        if (ticket.getState() == TicketState.canceled
                || ticket.getState() == TicketState.ready
                || ticket.getState() == TicketState.pickedUp) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Impossible d'annuler un ticket à l'état " + ticket.getState());
        }
        ticket.setState(TicketState.canceled);
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Ticket " + id + " introuvable"));
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTicketsByRestaurant(Long restaurantId) {
        return ticketRepository.findByRestaurantId(restaurantId);
    }

    // Vérifie que le ticket est dans l'état attendu
    private void checkState(Ticket ticket, TicketState expected) {
        if (ticket.getState() != expected) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le ticket " + ticket.getId() + " est à l'état " + ticket.getState()
                            + " (attendu : " + expected + ")");
        }
    }

    private LineItems copyLineItem(LineItems item) {
        LineItems newItem = new LineItems();
        newItem.setQuantite(item.getQuantite());
        newItem.setIdMenu(item.getIdMenu());
        return newItem;
    }
}