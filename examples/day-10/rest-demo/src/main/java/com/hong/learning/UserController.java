package com.hong.learning;

import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final Map<Long, User> USERS =
            new ConcurrentHashMap<>(Map.of(1001L, new User(1001L, "hong")));
    private static final AtomicLong NEXT_ID = new AtomicLong(1001L);

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody CreateUserRequest request) {
        String nickname = request.getNickname();
        if (nickname == null || nickname.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Long id = NEXT_ID.incrementAndGet();
        User user = new User(id, nickname.strip());
        USERS.put(id, user);
        return user;
    }

    @GetMapping
    public List<User> listUsers(
            @RequestParam(name = "nickname", defaultValue = "") String nickname) {
        return USERS.values().stream()
                .filter(user -> nickname.isBlank() || user.getNickname().equals(nickname))
                .toList();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") Long id) {
        User user = USERS.get(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return user;
    }
}
