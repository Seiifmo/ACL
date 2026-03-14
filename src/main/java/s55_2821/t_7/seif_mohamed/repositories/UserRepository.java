package s55_2821.t_7.seif_mohamed.repositories;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import s55_2821.t_7.seif_mohamed.models.User;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepository {

    private final List<User> users;
    private final java.io.File jsonFile;

    public UserRepository() {
        InputStream inputStream = getClass().getResourceAsStream("/users.json");
        if (inputStream == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to read users.json");
        }

        java.io.File resolvedJsonFile;
        try {
            resolvedJsonFile = new java.io.File(getClass().getResource("/users.json").toURI());
        } catch (Exception e) {
            resolvedJsonFile = new java.io.File("/data/users.json");
        }
        this.jsonFile = resolvedJsonFile;

        ObjectMapper objectMapper = createObjectMapper();
        try {
            this.users = objectMapper.readValue(inputStream, new TypeReference<List<User>>() {});
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to parse users.json",
                    e);
        }
    }

    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    public List<User> findAll() {
        return users;
    }

    public Optional<User> findById(String id) {
        return users.stream()
                .filter(u -> id != null && id.equals(u.getId()))
                .findFirst();
    }

    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        return users.stream()
                .filter(u -> username.equalsIgnoreCase(u.getUsername()))
                .findFirst();
    }

    public User save(User user) {
        user.setId(UUID.randomUUID().toString());
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(java.time.LocalDateTime.now());
        }
        users.add(user);
        try {
            createObjectMapper().writeValue(jsonFile, users);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to write users.json",
                    e);
        }
        return user;
    }

    public Optional<User> update(String id, User updated) {
        Optional<User> existing = findById(id);
        if (existing.isEmpty()) return Optional.empty();

        User user = existing.get();
        if (updated.getUsername() != null) user.setUsername(updated.getUsername());
        if (updated.getEmail() != null) user.setEmail(updated.getEmail());

        try {
            createObjectMapper().writeValue(jsonFile, users);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to write users.json",
                    e);
        }

        return Optional.of(user);
    }

    public boolean deleteById(String id) {
        boolean removed = users.removeIf(u -> id != null && id.equals(u.getId()));
        if (removed) {
            try {
                createObjectMapper().writeValue(jsonFile, users);
            } catch (Exception e) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Unable to write users.json",
                        e);
            }
        }
        return removed;
    }
}