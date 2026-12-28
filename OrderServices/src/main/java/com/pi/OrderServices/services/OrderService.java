package com.pi.OrderServices.services;

import com.pi.OrderServices.client.KitchenClient;
import com.pi.OrderServices.entities.DeliveryInfo;
import com.pi.OrderServices.entities.Order;
import com.pi.OrderServices.entities.OrderLineItems;
import com.pi.OrderServices.entities.OrderStatus;
import com.pi.OrderServices.config.KafkaTopicConfig;
import com.pi.OrderServices.messages.OrderCreatedEventMessage;
import com.pi.OrderServices.messages.OrderLineItemMessage;
import com.pi.OrderServices.messages.OrderResponseMessage;
import com.pi.OrderServices.messages.TicketCreatedEventMessage;
import com.pi.OrderServices.repositories.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);


    public static final int MAX_TICKETS_EN_COURS = 5;

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderCreatedEventMessage> kafkaTemplate;
    private final KitchenClient kitchenClient;

    public OrderService(OrderRepository orderRepository,
                        KafkaTemplate<String, OrderCreatedEventMessage> kafkaTemplate,
                        KitchenClient kitchenClient) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.kitchenClient = kitchenClient;
    }


    public Order createOrder(Order request) {
        verifierChargeCuisine(request.getRestaurantId());

        Order order = new Order();
        order.setConsumerId(request.getConsumerId());
        order.setRestaurantId(request.getRestaurantId());
        order.setDeliveryInfo(request.getDeliveryInfo());
        order.setStatus(OrderStatus.created);

        if (request.getOrderLineItems() != null) {
            for (OrderLineItems item : request.getOrderLineItems()) {
                order.addLineItem(copyLineItem(item));
            }
        }

        Order savedOrder = orderRepository.save(order);
        sendOrderMessage(savedOrder);
        return savedOrder;   // le client reçoit tout de suite la commande à l'état "created"
    }

    // Contrôle de charge : la cuisine est consultée AVANT d'accepter la commande
    private void verifierChargeCuisine(Long restaurantId) {
        if (restaurantId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "restaurantId est obligatoire");
        }
        long ticketsEnCours;
        try {
            ticketsEnCours = kitchenClient.countTickets(restaurantId, "accepted");
        } catch (RestClientException | IllegalStateException e) {
            // Kitchen injoignable : on ne peut pas vérifier la charge, on refuse
            log.warn("Kitchen injoignable pour le restaurant {} : {}", restaurantId, e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Kitchen indisponible : impossible de vérifier la charge de la cuisine");
        }
        log.info("Restaurant {} : {} ticket(s) en cours en cuisine", restaurantId, ticketsEnCours);

        if (ticketsEnCours >= MAX_TICKETS_EN_COURS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Commande refusée : la cuisine du restaurant " + restaurantId + " a déjà "
                            + ticketsEnCours + " tickets en cours (maximum " + MAX_TICKETS_EN_COURS + ")");
        }
    }

    // Construit l'événement (avec les lignes de commande) et l'envoie dans order-created.
    // L'envoi est fait APRÈS le commit de la transaction : sinon Kitchen ou Restaurant
    // pourraient répondre avant que la commande soit réellement enregistrée en base.
    public void sendOrderMessage(Order order) {
        List<OrderLineItemMessage> items = order.getOrderLineItems().stream()
                .map(i -> new OrderLineItemMessage(i.getIdMenu(), i.getQuantite()))
                .toList();

        OrderCreatedEventMessage event = new OrderCreatedEventMessage(
                order.getId(),
                order.getConsumerId(),
                order.getRestaurantId(),
                order.getStatus().name(),
                items
        );
        Runnable envoi = () -> {
            kafkaTemplate.send(KafkaTopicConfig.ORDER_CREATED_TOPIC, String.valueOf(event.getOrderId()), event);
            log.info("Commande {} envoyée dans {}", event.getOrderId(), KafkaTopicConfig.ORDER_CREATED_TOPIC);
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


    public void handleRestaurantResponse(OrderResponseMessage response) {
        Order order = orderRepository.findById(response.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("Réponse reçue pour une commande inconnue : {}", response.getOrderId());
            return;
        }
        if (response.isDisponible()) {
            log.info("Commande {} validée par Restaurant ({})", order.getId(), response.getMessage());
            return;
        }
        if (order.getStatus() == OrderStatus.canceled || order.getStatus() == OrderStatus.ready) {
            log.info("Commande {} déjà à l'état {}, réponse ignorée", order.getId(), order.getStatus());
            return;
        }
        order.setStatus(OrderStatus.canceled);
        orderRepository.save(order);
        log.info("Commande {} -> canceled ({})", order.getId(), response.getMessage());
    }

    // TicketCreatedEvent reçu de Kitchen (topic ticket-events) :
    // la commande passe à "accepted" et le temps de livraison est mis à jour
    public void handleTicketCreated(TicketCreatedEventMessage event) {
        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("Ticket {} reçu pour une commande inconnue : {}", event.getTicketId(), event.getOrderId());
            return;
        }
        // Si la commande a été annulée entre-temps (client ou Restaurant), on n'y touche plus
        if (order.getStatus() != OrderStatus.created) {
            log.info("Commande {} déjà à l'état {}, ticket {} ignoré",
                    order.getId(), order.getStatus(), event.getTicketId());
            return;
        }

        DeliveryInfo deliveryInfo = order.getDeliveryInfo();
        if (deliveryInfo == null) {
            deliveryInfo = new DeliveryInfo();
            order.setDeliveryInfo(deliveryInfo);
        }

        int preparing = event.getPreparingTime() != null ? event.getPreparingTime() : 0;
        int pickedUp = event.getPickedUpTime() != null ? event.getPickedUpTime() : 0;
        deliveryInfo.setDeliveryTime(preparing + pickedUp);

        order.setStatus(OrderStatus.accepted);
        orderRepository.save(order);
        log.info("Commande {} -> accepted (ticket {}, livraison estimée dans {} min)",
                order.getId(), event.getTicketId(), deliveryInfo.getDeliveryTime());
    }

    // cancelOrder : passer l'état à "canceled"
    public Order cancelOrder(Long id) {
        Order order = getOrder(id);

        if (order.getStatus() == OrderStatus.canceled) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La commande " + id + " est déjà annulée");
        }
        if (order.getStatus() == OrderStatus.ready) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La commande " + id + " est déjà prête, elle ne peut plus être annulée");
        }

        order.setStatus(OrderStatus.canceled);
        return orderRepository.save(order);
    }

    // reviseOrder : modifier les données de la commande.
    // Si le restaurant ou les menus changent, la commande repasse à "created"
    // et est renvoyée à Restaurant pour une nouvelle vérification.
    public Order reviseOrder(Long id, Order request) {
        Order order = getOrder(id);

        if (order.getStatus() == OrderStatus.canceled || order.getStatus() == OrderStatus.ready) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Impossible de modifier une commande à l'état " + order.getStatus());
        }

        boolean aVerifier = false;

        if (request.getConsumerId() != null) order.setConsumerId(request.getConsumerId());
        if (request.getDeliveryInfo() != null) order.setDeliveryInfo(request.getDeliveryInfo());

        if (request.getRestaurantId() != null && !request.getRestaurantId().equals(order.getRestaurantId())) {
            order.setRestaurantId(request.getRestaurantId());
            aVerifier = true;
        }
        if (request.getOrderLineItems() != null && !request.getOrderLineItems().isEmpty()) {
            order.getOrderLineItems().clear();
            for (OrderLineItems item : request.getOrderLineItems()) {
                order.addLineItem(copyLineItem(item));
            }
            aVerifier = true;
        }

        if (aVerifier) {
            order.setStatus(OrderStatus.created);
        }
        Order saved = orderRepository.save(order);
        if (aVerifier) {
            sendOrderMessage(saved);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Commande " + id + " introuvable"));
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private OrderLineItems copyLineItem(OrderLineItems source) {
        OrderLineItems item = new OrderLineItems();
        item.setIdMenu(source.getIdMenu());
        item.setQuantite(source.getQuantite());
        return item;
    }
}
