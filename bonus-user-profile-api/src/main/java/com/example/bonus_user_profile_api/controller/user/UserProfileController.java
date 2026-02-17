package com.example.bonus_user_profile_api.controller.user;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.bonus_user_profile_api.model.user.UserProfile;
import com.example.bonus_user_profile_api.model.user.ApiResponse;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private List<UserProfile> users = new ArrayList<>();

    public UserProfileController() {
        users.add(new UserProfile(1L, "alice_ineza", "alice.ineza@example.rw", "Alice Ineza", 27, "Rwanda", "Software engineer in Kigali", true));
        users.add(new UserProfile(2L, "jean_mugisha", "jean.mugisha@example.rw", "Jean Claude Mugisha", 32, "Rwanda", "University lecturer in Huye", true));
        users.add(new UserProfile(3L, "diane_umutoni", "diane.umutoni@example.rw", "Diane Umutoni", 24, "Rwanda", "Tour guide in Musanze", false));
        users.add(new UserProfile(4L, "eric_habimana", "eric.habimana@example.rw", "Eric Habimana", 29, "Rwanda", "Hotel manager in Rubavu", true));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserProfile>>> getAllUsers() {
        ApiResponse<List<UserProfile>> response = new ApiResponse<>(true, "Fetched all user profiles", users);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserProfile>> getUserById(@PathVariable Long id) {
        return users.stream()
                .filter(user -> user.getUserId().equals(id))
                .findFirst()
                .map(user -> new ResponseEntity<>(new ApiResponse<>(true, "User profile found", user), HttpStatus.OK))
                .orElse(new ResponseEntity<>(new ApiResponse<>(false, "User profile not found", null), HttpStatus.NOT_FOUND));
    }

    @GetMapping("/search/username")
    public ResponseEntity<ApiResponse<List<UserProfile>>> searchByUsername(@RequestParam String username) {
        List<UserProfile> result = users.stream()
                .filter(user -> user.getUsername().equalsIgnoreCase(username))
                .collect(Collectors.toList());
        ApiResponse<List<UserProfile>> response = new ApiResponse<>(true, "Search by username completed", result);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/search/country")
    public ResponseEntity<ApiResponse<List<UserProfile>>> searchByCountry(@RequestParam String country) {
        List<UserProfile> result = users.stream()
                .filter(user -> user.getCountry().equalsIgnoreCase(country))
                .collect(Collectors.toList());
        ApiResponse<List<UserProfile>> response = new ApiResponse<>(true, "Search by country completed", result);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/search/age-range")
    public ResponseEntity<ApiResponse<List<UserProfile>>> searchByAgeRange(
            @RequestParam int minAge,
            @RequestParam int maxAge) {
        List<UserProfile> result = users.stream()
                .filter(user -> user.getAge() >= minAge && user.getAge() <= maxAge)
                .collect(Collectors.toList());
        ApiResponse<List<UserProfile>> response = new ApiResponse<>(true, "Search by age range completed", result);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserProfile>> addUser(@RequestBody UserProfile userProfile) {
        users.add(userProfile);
        ApiResponse<UserProfile> response = new ApiResponse<>(true, "User profile created successfully", userProfile);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserProfile>> updateUser(@PathVariable Long id, @RequestBody UserProfile updated) {
        for (int i = 0; i < users.size(); i++) {
            UserProfile existing = users.get(i);
            if (existing.getUserId().equals(id)) {
                existing.setUsername(updated.getUsername());
                existing.setEmail(updated.getEmail());
                existing.setFullName(updated.getFullName());
                existing.setAge(updated.getAge());
                existing.setCountry(updated.getCountry());
                existing.setBio(updated.getBio());
                existing.setActive(updated.isActive());
                ApiResponse<UserProfile> response = new ApiResponse<>(true, "User profile updated successfully", existing);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
        }
        ApiResponse<UserProfile> response = new ApiResponse<>(false, "User profile not found", null);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<UserProfile>> activateUser(@PathVariable Long id) {
        for (int i = 0; i < users.size(); i++) {
            UserProfile existing = users.get(i);
            if (existing.getUserId().equals(id)) {
                existing.setActive(true);
                ApiResponse<UserProfile> response = new ApiResponse<>(true, "User profile activated", existing);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
        }
        ApiResponse<UserProfile> response = new ApiResponse<>(false, "User profile not found", null);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<UserProfile>> deactivateUser(@PathVariable Long id) {
        for (int i = 0; i < users.size(); i++) {
            UserProfile existing = users.get(i);
            if (existing.getUserId().equals(id)) {
                existing.setActive(false);
                ApiResponse<UserProfile> response = new ApiResponse<>(true, "User profile deactivated", existing);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
        }
        ApiResponse<UserProfile> response = new ApiResponse<>(false, "User profile not found", null);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        boolean removed = users.removeIf(user -> user.getUserId().equals(id));
        if (removed) {
            ApiResponse<Void> response = new ApiResponse<>(true, "User profile deleted successfully", null);
            return new ResponseEntity<>(response, HttpStatus.NO_CONTENT);
        }
        ApiResponse<Void> response = new ApiResponse<>(false, "User profile not found", null);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
}
