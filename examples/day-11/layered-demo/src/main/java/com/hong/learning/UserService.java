package com.hong.learning;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final Map<Long, User> users =
            new ConcurrentHashMap<>(Map.of(1001L, new User(1001L, "hong")));
    private final AtomicLong nextId = new AtomicLong(1001L);

    public User getUser(Long id) {
        return users.get(id);
    }

    public List<User> listUsers(String nickname) {
        return users.values().stream()
                .filter(user -> nickname.isBlank() || user.getNickname().equals(nickname))
                .toList();
    }

    public User createUser(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }

        Long id = nextId.incrementAndGet();
        User user = new User(id, nickname.strip());
        users.put(id, user);
        return user;
    }

    public User updateUser(Long id, String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }

        return users.computeIfPresent(id,
                (key, oldUser) -> new User(key, nickname.strip()));
    }

    public boolean deleteUser(Long id) {
        User removedUser = users.remove(id);
        return removedUser != null;
    }
}
