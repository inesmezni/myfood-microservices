package com.pi.RestaurantServices.controllers;

import com.pi.RestaurantServices.entities.Menu;
import com.pi.RestaurantServices.entities.Restaurant;
import com.pi.RestaurantServices.services.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // ---------- RESTAURANT ----------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Restaurant createRestaurant(@RequestBody Restaurant restaurant) {
        return restaurantService.createRestaurant(restaurant);
    }

    @GetMapping
    public List<Restaurant> getAll() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/ville/{ville}")
    public List<Restaurant> getByVille(@PathVariable String ville) {
        return restaurantService.getRestaurantsByVille(ville);
    }

    @GetMapping("/cite/{cite}")
    public List<Restaurant> getByCite(@PathVariable String cite) {
        return restaurantService.getRestaurantsByCite(cite);
    }

    @GetMapping("/{numero}")
    public Restaurant getRestaurant(@PathVariable Long numero) {
        return restaurantService.getRestaurant(numero);
    }

    @PutMapping("/{numero}")
    public Restaurant updateRestaurant(@PathVariable Long numero, @RequestBody Restaurant restaurant) {
        return restaurantService.updateRestaurant(numero, restaurant);
    }

    @DeleteMapping("/{numero}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRestaurant(@PathVariable Long numero) {
        restaurantService.deleteRestaurant(numero);
    }

    // ---------- MENU ----------

    @PostMapping("/{numero}/menus")
    @ResponseStatus(HttpStatus.CREATED)
    public Menu addMenu(@PathVariable Long numero, @RequestBody Menu menu) {
        return restaurantService.addMenu(numero, menu);
    }

    @GetMapping("/{numero}/menus")
    public List<Menu> getMenus(@PathVariable Long numero) {
        return restaurantService.getMenus(numero);
    }

    @GetMapping("/menus/{idMenu}")
    public Menu getMenu(@PathVariable Long idMenu) {
        return restaurantService.getMenu(idMenu);
    }

    @PutMapping("/menus/{idMenu}")
    public Menu updateMenu(@PathVariable Long idMenu, @RequestBody Menu menu) {
        return restaurantService.updateMenu(idMenu, menu);
    }

    @DeleteMapping("/menus/{idMenu}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenu(@PathVariable Long idMenu) {
        restaurantService.deleteMenu(idMenu);
    }
}