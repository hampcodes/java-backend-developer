package com.example.bookstore.service;

import com.example.bookstore.model.Book;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final List<Book> books = new ArrayList<>();

    @PostConstruct
    public void init() {
        books.add(new Book("978-0-13-468599-1", "Spring en Acción", "Craig Walls", 49.99, 10));
        books.add(new Book("978-0-13-468559-5", "Java Efectivo", "Joshua Bloch", 45.50, 5));
        books.add(new Book("978-0-20-163361-0", "Clean Code", "Robert C. Martin", 42.00, 8));
    }

    public List<Book> findAll() {
        return books;
    }

    public Book findByIsbn(String isbn) {
        return books.stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Libro no encontrado con ISBN: " + isbn));
    }

    public Book create(Book book) {
        validateRequiredFields(book);
        validatePrice(book.getPrice());
        validateStock(book.getStock());
        validateUniqueIsbn(book.getIsbn());

        books.add(book);
        return book;
    }

    public Book update(String isbn, Book bookData) {
        Book existing = findByIsbn(isbn);

        if (bookData.getTitle() != null) {
            existing.setTitle(bookData.getTitle());
        }
        if (bookData.getAuthor() != null) {
            existing.setAuthor(bookData.getAuthor());
        }
        if (bookData.getPrice() > 0) {
            validatePrice(bookData.getPrice());
            existing.setPrice(bookData.getPrice());
        }
        if (bookData.getStock() >= 0) {
            existing.setStock(bookData.getStock());
        }

        return existing;
    }

    public void delete(String isbn) {
        Book book = findByIsbn(isbn);

        if (book.getStock() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar: el libro tiene " + book.getStock() + " unidades en stock");
        }

        books.remove(book);
    }

    private void validateRequiredFields(Book book) {
        if (book.getIsbn() == null || book.getIsbn().isBlank() ||
                book.getTitle() == null || book.getTitle().isBlank() ||
                book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los campos isbn, title y author son obligatorios");
        }
    }

    private void validatePrice(double price) {
        if (price <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio debe ser mayor a 0");
        }
    }

    private void validateStock(int stock) {
        if (stock < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El stock no puede ser negativo");
        }
    }

    private void validateUniqueIsbn(String isbn) {
        Optional<Book> existing = books.stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst();

        if (existing.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un libro con ISBN: " + isbn);
        }
    }
}
