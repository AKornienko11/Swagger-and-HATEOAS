package com.example.demo;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<UserDTO> findAll();
    Optional<UserDTO> findById(Long id);
    UserDTO createUser(UserDTO userDTO);

    void updateUser(UserDTO userDTO);
    void deleteUser(Long id);
}

