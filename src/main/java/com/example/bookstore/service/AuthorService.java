package com.example.bookstore.service;

import com.example.bookstore.model.Author;
import com.example.bookstore.repository.AuthorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public List<Author> findAll() { return authorRepository.findAll(); }

    public Author findById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Autor no encontrado con ID: " + id));
    }

    public Author create(Author author) {
        if (author.getName() == null || author.getName().isBlank() ||
                author.getNationality() == null || author.getNationality().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los campos name y nationality son obligatorios");
        }
        return authorRepository.save(author);
    }
}
