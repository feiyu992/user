package com.example.demo.service.impl;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import com.example.demo.util.PasswordUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final Map<String, User> tokenStore = new ConcurrentHashMap<>();

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            return null;
        }
        User user = userOpt.get();
        boolean passwordMatches = user.getPassword().startsWith("$2a$") 
            ? PasswordUtil.matches(password, user.getPassword())
            : user.getPassword().equals(password);
        if (!passwordMatches) {
            return null;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, user);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole().name());
        return result;
    }

    @Override
    public void logout(String token) {
        if (token != null) {
            tokenStore.remove(token);
        }
    }

    @Override
    public User getUserByToken(String token) {
        return token == null ? null : tokenStore.get(token);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User createUser(String username, String password, String email, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.encode(password));
        user.setEmail(email);
        user.setRole(role);
        return userRepository.save(user);
    }

    @Override
    public Optional<User> updateUser(Long id, String username, String email, Role role) {
        Optional<User> existOpt = userRepository.findById(id);
        if (!existOpt.isPresent()) {
            return Optional.empty();
        }
        User exist = existOpt.get();
        Optional<User> byName = userRepository.findByUsername(username);
        if (byName.isPresent() && !byName.get().getId().equals(id)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        exist.setUsername(username);
        exist.setEmail(email);
        exist.setRole(role);
        return Optional.of(userRepository.save(exist));
    }

    @Override
    public boolean deleteUser(Long id) {
        if (!userRepository.findById(id).isPresent()) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }

    @Override
    public List<User> searchUsers(String keyword) {
        return userRepository.findByUsernameContaining(keyword);
    }
}
