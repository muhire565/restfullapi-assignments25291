package com.example.question4_E_Commerce_Product_api.controller.product;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.question4_E_Commerce_Product_api.model.product.Product;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private List<Product> products = new ArrayList<>();

    public ProductController() {
        products.add(new Product(1L, "Rwandan Arabica Coffee 1kg", "Single origin Arabica beans from Northern Province", 12000.0, "Food and Drinks", 50, "Kigali Coffee Co."));
        products.add(new Product(2L, "Agaseke Woven Basket", "Traditional handwoven basket from local artisans", 15000.0, "Handcrafts", 20, "Agaseke Art"));
        products.add(new Product(3L, "Kitenge Fabric 6 yards", "Colorful Rwandan kitenge fabric", 18000.0, "Fashion", 35, "Nyamirambo Styles"));
        products.add(new Product(4L, "Made in Rwanda Leather Sandals", "Handmade leather sandals", 22000.0, "Fashion", 15, "Kigali Leather"));
        products.add(new Product(5L, "Single Origin Tea from Nyungwe", "Premium loose leaf tea from Nyungwe highlands", 8000.0, "Food and Drinks", 40, "Nyungwe Tea Co."));
        products.add(new Product(6L, "Banana Wine 750ml", "Local banana wine from Rwanda", 9000.0, "Beverages", 25, "Rwabwana Winery"));
        products.add(new Product(7L, "Kigali City Hoodie", "Hoodie branded with Kigali skyline", 25000.0, "Fashion", 10, "CityWear Rwanda"));
        products.add(new Product(8L, "Imigongo Wall Art", "Traditional geometric wall art", 45000.0, "Handcrafts", 5, "Imigongo Arts"));
        products.add(new Product(9L, "Rwanda Tourism Mug", "Ceramic mug with gorilla illustration", 7000.0, "Gifts", 0, "VisitRwanda Gifts"));
        products.add(new Product(10L, "Solar Lantern", "Portable solar-powered lantern", 30000.0, "Electronics", 18, "GreenLight Rwanda"));
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "limit", required = false) Integer limit) {

        if (page == null || limit == null || page < 1 || limit < 1) {
            return new ResponseEntity<>(products, HttpStatus.OK);
        }

        int fromIndex = (page - 1) * limit;
        if (fromIndex >= products.size()) {
            return new ResponseEntity<>(List.of(), HttpStatus.OK);
        }

        int toIndex = Math.min(fromIndex + limit, products.size());
        List<Product> paged = products.subList(fromIndex, toIndex);
        return new ResponseEntity<>(paged, HttpStatus.OK);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Product> getProductById(@PathVariable Long productId) {
        return products.stream()
                .filter(product -> product.getProductId().equals(productId))
                .findFirst()
                .map(product -> new ResponseEntity<>(product, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        List<Product> result = products.stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(category))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<Product>> getProductsByBrand(@PathVariable String brand) {
        List<Product> result = products.stream()
                .filter(product -> product.getBrand().equalsIgnoreCase(brand))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam("keyword") String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        List<Product> result = products.stream()
                .filter(product -> product.getName().toLowerCase().contains(lowerKeyword)
                        || product.getDescription().toLowerCase().contains(lowerKeyword))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<Product>> getProductsByPriceRange(
            @RequestParam("min") Double min,
            @RequestParam("max") Double max) {
        List<Product> result = products.stream()
                .filter(product -> product.getPrice() >= min && product.getPrice() <= max)
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/in-stock")
    public ResponseEntity<List<Product>> getProductsInStock() {
        List<Product> result = products.stream()
                .filter(product -> product.getStockQuantity() > 0)
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        products.add(product);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long productId, @RequestBody Product updatedProduct) {
        for (int i = 0; i < products.size(); i++) {
            Product existing = products.get(i);
            if (existing.getProductId().equals(productId)) {
                existing.setName(updatedProduct.getName());
                existing.setDescription(updatedProduct.getDescription());
                existing.setPrice(updatedProduct.getPrice());
                existing.setCategory(updatedProduct.getCategory());
                existing.setStockQuantity(updatedProduct.getStockQuantity());
                existing.setBrand(updatedProduct.getBrand());
                return new ResponseEntity<>(existing, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PatchMapping("/{productId}/stock")
    public ResponseEntity<Product> updateStockQuantity(
            @PathVariable Long productId,
            @RequestParam("quantity") int quantity) {
        for (int i = 0; i < products.size(); i++) {
            Product existing = products.get(i);
            if (existing.getProductId().equals(productId)) {
                existing.setStockQuantity(quantity);
                return new ResponseEntity<>(existing, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId) {
        boolean removed = products.removeIf(product -> product.getProductId().equals(productId));
        if (removed) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
