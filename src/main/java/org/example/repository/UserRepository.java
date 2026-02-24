package org.example.repository;

import org.example.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class UserRepository {

    private final List<User> users = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Cannot save null user");
        }

        if (user.getId() == null) {
            user.setId(idGenerator.incrementAndGet());
        }

        users.removeIf(u -> u.getId() != null && u.getId().equals(user.getId()));
        users.add(user);

        return user;
    }

    public Optional<User> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }

        return users.stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equals(email))
                .findFirst();
    }

    public Optional<User> findByCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return Optional.empty();
        }

        return users.stream()
                .filter(u -> u.getCpf() != null && u.getCpf().equals(cpf))
                .findFirst();
    }

    public Optional<User> findByRg(String rg) {
        if (rg == null || rg.trim().isEmpty()) {
            return Optional.empty();
        }

        return users.stream()
                .filter(u -> u.getRg() != null && u.getRg().equals(rg))
                .findFirst();
    }

    public Optional<User> findByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return Optional.empty();
        }

        return users.stream()
                .filter(u -> u.getPhone() != null && u.getPhone().equals(phone))
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    public boolean existsByCpf(String cpf) {
        return findByCpf(cpf).isPresent();
    }

    public boolean existsByRg(String rg) {
        return findByRg(rg).isPresent();
    }

    public boolean existsByPhone(String phone) {
        return findByPhone(phone).isPresent();
    }

    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    public int count() {
        return users.size();
    }

    public void clear() {
        users.clear();
        idGenerator.set(0);
    }

    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        return users.removeIf(u -> u.getId() != null && u.getId().equals(id));
    }
}