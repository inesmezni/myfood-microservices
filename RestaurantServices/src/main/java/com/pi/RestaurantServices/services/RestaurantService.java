package com.pi.RestaurantServices.services;

import com.pi.RestaurantServices.entities.Menu;
import com.pi.RestaurantServices.entities.Restaurant;
import com.pi.RestaurantServices.messages.OrderCreatedEventMessage;
import com.pi.RestaurantServices.messages.OrderLineItemMessage;
import com.pi.RestaurantServices.messages.OrderResponseMessage;
import com.pi.RestaurantServices.repositories.MenuRepository;
import com.pi.RestaurantServices.repositories.RestaurantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             MenuRepository menuRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;
    }

    // ---------- RESTAURANT ----------

    // createRestaurant : ajouter un restaurant (avec ou sans menus)
    public Restaurant createRestaurant(Restaurant request) {
        if (request.getNumero() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le numéro est obligatoire");
        }
        if (restaurantRepository.existsById(request.getNumero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un restaurant avec le numéro " + request.getNumero() + " existe déjà");
        }
        Restaurant restaurant = new Restaurant();
        restaurant.setNumero(request.getNumero());
        restaurant.setNom(request.getNom());
        restaurant.setRue(request.getRue());
        restaurant.setCite(request.getCite());
        restaurant.setVille(request.getVille());

        if (request.getMenus() != null) {
            for (Menu m : request.getMenus()) {
                restaurant.addMenu(copyMenu(m));
            }
        }
        return restaurantRepository.save(restaurant);
    }

    // updateRestaurant : modifier nom / adresse
    public Restaurant updateRestaurant(Long numero, Restaurant request) {
        Restaurant restaurant = getRestaurant(numero);
        if (request.getNom() != null) restaurant.setNom(request.getNom());
        if (request.getRue() != null) restaurant.setRue(request.getRue());
        if (request.getCite() != null) restaurant.setCite(request.getCite());
        if (request.getVille() != null) restaurant.setVille(request.getVille());
        return restaurantRepository.save(restaurant);
    }

    public void deleteRestaurant(Long numero) {
        restaurantRepository.delete(getRestaurant(numero));
    }

    @Transactional(readOnly = true)
    public Restaurant getRestaurant(Long numero) {
        return restaurantRepository.findById(numero)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Restaurant " + numero + " introuvable"));
    }

    @Transactional(readOnly = true)
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Restaurant> getRestaurantsByVille(String ville) {
        return restaurantRepository.findByVilleIgnoreCase(ville);
    }

    @Transactional(readOnly = true)
    public List<Restaurant> getRestaurantsByCite(String cite) {
        return restaurantRepository.findByCiteIgnoreCase(cite);
    }

    // ---------- MENU ----------

    // addMenu : ajouter un menu à un restaurant
    public Menu addMenu(Long numero, Menu request) {
        Restaurant restaurant = getRestaurant(numero);
        if (request.getPrix() == null || request.getPrix() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le prix doit être positif");
        }
        Menu menu = copyMenu(request);
        restaurant.addMenu(menu);
        return menuRepository.save(menu);
    }

    @Transactional(readOnly = true)
    public List<Menu> getMenus(Long numero) {
        return getRestaurant(numero).getMenus();
    }

    @Transactional(readOnly = true)
    public Menu getMenu(Long idMenu) {
        return menuRepository.findById(idMenu)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Menu " + idMenu + " introuvable"));
    }

    // updateMenu : modifier nom / prix d'un menu
    public Menu updateMenu(Long idMenu, Menu request) {
        Menu menu = getMenu(idMenu);
        if (request.getNom() != null) menu.setNom(request.getNom());
        if (request.getPrix() != null) {
            if (request.getPrix() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le prix doit être positif");
            }
            menu.setPrix(request.getPrix());
        }
        return menuRepository.save(menu);
    }

    public void deleteMenu(Long idMenu) {
        Menu menu = getMenu(idMenu);
        menu.getRestaurant().getMenus().remove(menu);   // orphanRemoval supprime la ligne
    }

    // ---------- VÉRIFICATION D'UNE COMMANDE (reçue via Kafka) ----------

    // Vérifie que le restaurant existe et que chaque menu commandé existe
    // et appartient bien à ce restaurant. Calcule aussi le montant total.
    @Transactional(readOnly = true)
    public OrderResponseMessage verifierCommande(OrderCreatedEventMessage event) {
        OrderResponseMessage response = new OrderResponseMessage();
        response.setOrderId(event.getOrderId());
        response.setRestaurantId(event.getRestaurantId());

        if (event.getRestaurantId() == null || !restaurantRepository.existsById(event.getRestaurantId())) {
            return refuser(response, "Restaurant " + event.getRestaurantId() + " introuvable");
        }
        if (event.getOrderLineItems() == null || event.getOrderLineItems().isEmpty()) {
            return refuser(response, "La commande ne contient aucun menu");
        }

        double total = 0;
        for (OrderLineItemMessage item : event.getOrderLineItems()) {
            if (item.getQuantite() == null || item.getQuantite() <= 0) {
                return refuser(response, "Quantité invalide pour le menu " + item.getIdMenu());
            }
            Menu menu = item.getIdMenu() == null ? null : menuRepository.findById(item.getIdMenu()).orElse(null);
            if (menu == null) {
                return refuser(response, "Menu " + item.getIdMenu() + " introuvable");
            }
            if (!menu.getRestaurant().getNumero().equals(event.getRestaurantId())) {
                return refuser(response, "Le menu " + item.getIdMenu()
                        + " n'appartient pas au restaurant " + event.getRestaurantId());
            }
            total += menu.getPrix() * item.getQuantite();
        }

        response.setDisponible(true);
        response.setMessage("Restaurant et menus disponibles");
        response.setMontantTotal(total);
        return response;
    }

    private OrderResponseMessage refuser(OrderResponseMessage response, String raison) {
        response.setDisponible(false);
        response.setMessage(raison);
        return response;
    }

    private Menu copyMenu(Menu m) {
        Menu menu = new Menu();
        menu.setNom(m.getNom());
        menu.setPrix(m.getPrix());
        return menu;
    }
}
