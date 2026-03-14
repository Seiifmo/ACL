package s55_2821.t_7.seif_mohamed.repositories;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import s55_2821.t_7.seif_mohamed.models.Note;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class NoteRepository {

    private final List<Note> notes;
    private final java.io.File jsonFile;

    public NoteRepository() {
        InputStream inputStream = getClass().getResourceAsStream("/notes.json");
        if (inputStream == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to read notes.json");
        }

        java.io.File resolvedJsonFile;
        try {
            resolvedJsonFile = new java.io.File(getClass().getResource("/notes.json").toURI());
        } catch (Exception e) {
            resolvedJsonFile = new java.io.File("/data/notes.json");
        }
        this.jsonFile = resolvedJsonFile;

        ObjectMapper objectMapper = createObjectMapper();
        try {
            this.notes = objectMapper.readValue(inputStream, new TypeReference<List<Note>>() {});
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to parse notes.json",
                    e);
        }
    }

    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    public List<Note> findAll() {
        return notes;
    }

    public Optional<Note> findById(String id) {
        return notes.stream()
                .filter(n -> id != null && id.equals(n.getId()))
                .findFirst();
    }

    public List<Note> findByUserId(String userId) {
        if (userId == null) return List.of();
        return notes.stream()
                .filter(n -> userId.equals(n.getUserId()))
                .collect(Collectors.toList());
    }

    public List<Note> findByTitleContainingIgnoreCase(String titleQuery) {
        if (titleQuery == null) return List.of();
        return notes.stream()
                .filter(n -> n.getTitle() != null && n.getTitle().toLowerCase().contains(titleQuery.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Note save(Note note) {
        note.setId(UUID.randomUUID().toString());
        if (note.getCreatedAt() == null) {
            note.setCreatedAt(java.time.LocalDateTime.now());
        }
        notes.add(note);
        try {
            createObjectMapper().writeValue(jsonFile, notes);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to write notes.json",
                    e);
        }
        return note;
    }

    public Optional<Note> update(String id, Note updated) {
        Optional<Note> existing = findById(id);
        if (existing.isEmpty()) return Optional.empty();

        Note note = existing.get();
        if (updated.getTitle() != null) note.setTitle(updated.getTitle());
        if (updated.getContent() != null) note.setContent(updated.getContent());
        if (updated.getUserId() != null) note.setUserId(updated.getUserId());

        try {
            createObjectMapper().writeValue(jsonFile, notes);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to write notes.json",
                    e);
        }

        return Optional.of(note);
    }

    public boolean deleteById(String id) {
        boolean removed = notes.removeIf(n -> id != null && id.equals(n.getId()));
        if (removed) {
            try {
                createObjectMapper().writeValue(jsonFile, notes);
            } catch (Exception e) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Unable to write notes.json",
                        e);
            }
        }
        return removed;
    }
}