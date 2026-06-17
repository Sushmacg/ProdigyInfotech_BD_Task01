package com.example.usersapi.service;

import com.example.usersapi.dto.UserCreateRequest;
import com.example.usersapi.dto.UserUpdateRequest;
import com.example.usersapi.exception.UserNotFoundException;
import com.example.usersapi.model.User;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    // In-memory storage. ConcurrentHashMap used for thread-safety under concurrent requests.
    private final Map<UUID, User> store = new ConcurrentHashMap<>();

    public Collection<User> findAll() {
        return store.values();
    }

    public User findById(UUID id) {
        User user = store.get(id);
        if (user == null) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        return user;
    }

    public User create(UserCreateRequest request) {
        UUID id = UUID.randomUUID();
        User user = new User(id, request.getName(), request.getEmail(), request.getAge());
        store.put(id, user);
        return user;
    }

    public User update(UUID id, UserUpdateRequest request) {
        User existing = findById(id); // throws 404 if absent

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        if (request.getAge() != null) {
            existing.setAge(request.getAge());
        }

        store.put(id, existing);
        return existing;
    }

    public void delete(UUID id) {
        if (!store.containsKey(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        store.remove(id);
    }
}
