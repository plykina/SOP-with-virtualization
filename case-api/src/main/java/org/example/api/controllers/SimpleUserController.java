package org.example.api.controllers;

import org.example.api.service.UserService;
import org.example.contract.dto.responses.UserResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simple/users")
public class SimpleUserController {

    private final UserService userService;

    public SimpleUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getUsers(@RequestParam(required = false) String position) {
        List<UserResponse> all = userService.findAllSimple();
        if (position == null || position.isBlank()) {
            return all;
        }
        return all.stream()
                .filter(u -> u.getPosition().name().equalsIgnoreCase(position))
                .toList();
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.findById(id);
    }
}
