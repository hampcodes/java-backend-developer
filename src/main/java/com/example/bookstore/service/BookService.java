package com.example.bookstore.service;

import com.example.bookstore.model.Author;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorService authorService;

    public BookService(BookRepository bookRepository, AuthorService authorService) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
    }

    public List<Book> findAll() { return bookRepository.findAll(); }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Libro no encontrado con ID: " + id));
    }

    public Book create(Book book, Long authorId) {
        validateRequiredFields(book);
        validatePrice(book.getPrice());
        validateStock(book.getStock());
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un libro con ISBN: " + book.getIsbn());
        }
        Author author = authorService.findById(authorId);
        book.setAuthor(author);
        return bookRepository.save(book);
    }

    public Book update(Long id, Book bookData) {
        Book existing = findById(id);
        if (bookData.getTitle() != null) existing.setTitle(bookData.getTitle());
        if (bookData.getPrice() > 0) {
            validatePrice(bookData.getPrice());
            existing.setPrice(bookData.getPrice());
        }
        if (bookData.getStock() >= 0) existing.setStock(bookData.getStock());
        return bookRepository.save(existing);
    }

    public void delete(Long id) {
        Book book = findById(id);
        if (book.getStock() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: tiene " + book.getStock() + " unidades en stock");
        }
        bookRepository.delete(book);
    }

    public List<Book> searchByAuthor(String authorName) {
        return bookRepository.findByAuthorNameContainingIgnoreCase(authorName);
    }

    private void validateRequiredFields(Book book) {
        if (book.getIsbn() == null || book.getIsbn().isBlank() ||
                book.getTitle() == null || book.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los campos isbn y title son obligatorios");
        }
    }
    private void validatePrice(double p) {
        if (p <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio debe ser mayor a 0");
    }
    private void validateStock(int s) {
        if (s < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock no puede ser negativo");
    }
}
