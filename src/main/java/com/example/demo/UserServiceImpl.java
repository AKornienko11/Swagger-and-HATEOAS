package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    @Autowired
    public UserServiceImpl(UserRepository repo) {
        this.repository = repo;

    }

    @Override
    public List<UserDTO> findAll() {
        return repository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UserDTO> findById(Long id) {
        return repository.findById(id).map(this::convertToDTO);
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        User user = convertFromDTO(userDTO);
        return convertToDTO(repository.save(user));
    }

    @Override
    public void updateUser(UserDTO userDTO) {
        if (!repository.existsById(userDTO.getId())) {
            throw new IllegalArgumentException("Пользователь не найден");
        }
        User userUpdate = convertFromDTO(userDTO);
        repository.save(userUpdate);

    }

    @Override
    public void deleteUser(Long id) {
        User deletedUser = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        repository.deleteById(id);
    }

    public UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        return dto;
    }

    public User convertFromDTO(UserDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        return user;
    }
}

