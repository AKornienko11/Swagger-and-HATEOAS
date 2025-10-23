package com.example.demo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping
public class UserController {


    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }


    @Operation(summary = "Find all users", description = "Users must exists")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content =
                    {@Content(mediaType = "application/json")})})
    @GetMapping
    public List<EntityModel<UserDTO>> getAllUsers() {
        List<UserDTO> users = service.findAll();
        return users.stream()
                .map(this::toEntityModel)
                .toList();
    }

    @Operation(summary = "Find user by ID",
            responses = {@ApiResponse(responseCode = "200", description = "OK"),
                    @ApiResponse(responseCode = "400", description = "Invalid ID supplied"),
                    @ApiResponse(responseCode = "404", description = "User not found",
                            content = @Content(mediaType = "application/json"))})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserDTO>> getUserById(@PathVariable Long id) {
        return service.findById(id)
                .map(user -> ResponseEntity.ok(toEntityModel(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new user",
            responses = {@ApiResponse(responseCode = "201", description = "OK")})
    @PostMapping
    public ResponseEntity<EntityModel<UserDTO>> createUser(@RequestBody UserDTO userDto) {
        UserDTO createdUser = service.createUser(userDto);
        return ResponseEntity.created(WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(UserController.class).getUserById(createdUser.getId())).toUri())
                .body(toEntityModel(createdUser));
    }

    @Operation(summary = "Update an existing user",
            responses = {@ApiResponse(responseCode = "200", description = "OK")})
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserDTO>> updateUser(@PathVariable Long id, @RequestBody UserDTO userDto) {
        service.updateUser(userDto);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete a user by ID",
            responses = {@ApiResponse(responseCode = "204", description = "User deleted")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<UserDTO> toEntityModel(UserDTO user) {
        EntityModel<UserDTO> resource = EntityModel.of(user);
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(UserController.class).getUserById(user.getId())).withSelfRel();
        resource.add(selfLink);
        return resource;
    }
}

