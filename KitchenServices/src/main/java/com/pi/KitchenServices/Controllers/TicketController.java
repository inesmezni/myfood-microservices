package com.pi.KitchenServices.Controllers;

import com.pi.KitchenServices.entities.Ticket;
import com.pi.KitchenServices.entities.TicketState;
import com.pi.KitchenServices.services.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket createTicket(@RequestBody Ticket ticket) {
        return ticketService.createTicket(ticket);
    }

    @PutMapping("/{id}/accept")
    public Ticket acceptTicket(@PathVariable Long id, @RequestBody Ticket ticket) {
        return ticketService.acceptTicket(id, ticket);              // objet Ticket entier
    }

    @PutMapping("/{id}/preparing")
    public Ticket preparing(@PathVariable Long id) {
        return ticketService.preparingTicket(id);                   // preparingTicket
    }

    @PutMapping("/{id}/ready")
    public Ticket ready(@PathVariable Long id) {
        return ticketService.readyTicket(id);                       // readyTicket
    }

    @PutMapping("/{id}/pickup")
    public Ticket pickUp(@PathVariable Long id) {
        return ticketService.pickedUpTicket(id);                    // pickedUpTicket
    }

    @PutMapping("/{id}/cancel")
    public Ticket cancel(@PathVariable Long id) {
        return ticketService.cancelTicket(id);
    }

    @GetMapping
    public List<Ticket> getAll() {
        return ticketService.getAllTickets();
    }

    // GET /tickets/count?restaurantId=X&state=accepted : utilisé par Order (contrôle de charge)
    @GetMapping("/count")
    public long countTickets(@RequestParam Long restaurantId,
                             @RequestParam(defaultValue = "accepted") TicketState state) {
        return ticketService.countTickets(restaurantId, state);
    }

    @GetMapping("/{id}")
    public Ticket getTicket(@PathVariable Long id) {
        return ticketService.getTicket(id);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<Ticket> getByRestaurant(@PathVariable Long restaurantId) {
        return ticketService.getTicketsByRestaurant(restaurantId);
    }
}