package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserService {
    Map<String, Object> login(String username, String password);
    void logout(String token);
    User getUserByToken(String token);
    List<User> getAllUsers();
    Optional<User> getUserById(Long id);
    User createUser(String username, String password, String email, Role role);
    Optional<User> updateUser(Long id, String username, String email, Role role);
    boolean deleteUser(Long id);
    List<User> searchUsers(String keyword);
}
