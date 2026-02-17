package com.example.question3_Restaurant_Menu_api.controller.menu;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.question3_Restaurant_Menu_api.model.menu.MenuItem;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private List<MenuItem> items = new ArrayList<>();

    public MenuController() {
        items.add(new MenuItem(1L, "Isombe na Ubugali", "Traditional cassava leaves with ugali", 3_500.0, "Main Course", true));
        items.add(new MenuItem(2L, "Brochette y'Inyama", "Grilled meat skewers served with fries", 2_500.0, "Main Course", true));
        items.add(new MenuItem(3L, "Ibishyimbo n'Ibirayi", "Beans served with boiled potatoes", 2_000.0, "Main Course", true));
        items.add(new MenuItem(4L, "Agatogo", "Plantain stew cooked with vegetables", 2_800.0, "Main Course", true));
        items.add(new MenuItem(5L, "Ikivuguto", "Traditional fermented milk", 800.0, "Beverage", true));
        items.add(new MenuItem(6L, "Passion Juice", "Fresh passion fruit juice", 1_500.0, "Beverage", true));
        items.add(new MenuItem(7L, "Fruit Salad", "Mixed seasonal fruits", 1_800.0, "Dessert", true));
        items.add(new MenuItem(8L, "Sambaza Snack", "Crispy fried small fish from Kivu", 2_200.0, "Appetizer", false));
    }

    @GetMapping
    public ResponseEntity<List<MenuItem>> getAllMenuItems() {
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> getMenuItemById(@PathVariable Long id) {
        return items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .map(item -> new ResponseEntity<>(item, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<MenuItem>> getMenuItemsByCategory(@PathVariable String category) {
        List<MenuItem> result = items.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/available")
    public ResponseEntity<List<MenuItem>> getAvailableMenuItems(@RequestParam("available") boolean available) {
        List<MenuItem> result = items.stream()
                .filter(item -> item.isAvailable() == available)
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MenuItem>> searchMenuItemsByName(@RequestParam String name) {
        List<MenuItem> result = items.stream()
                .filter(item -> item.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItem menuItem) {
        items.add(menuItem);
        return new ResponseEntity<>(menuItem, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<MenuItem> toggleAvailability(@PathVariable Long id) {
        for (int i = 0; i < items.size(); i++) {
            MenuItem existing = items.get(i);
            if (existing.getId().equals(id)) {
                existing.setAvailable(!existing.isAvailable());
                return new ResponseEntity<>(existing, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
        boolean removed = items.removeIf(item -> item.getId().equals(id));
        if (removed) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
