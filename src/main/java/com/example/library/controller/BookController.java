package com.example.library.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.library.dto.BookRequest;
import com.example.library.entity.Book;
import com.example.library.repository.BookRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookRepository repo;

    // Add Book
    @PostMapping
    public ResponseEntity<Book> addBook(
            @Valid @RequestBody BookRequest request) {

        Book book = new Book();

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies());

        return ResponseEntity.status(201)
                .body(repo.save(book));
    }

    // Get All Books
    @GetMapping
    public List<Book> getAllBooks() {
        return repo.findAll();
    }

    // Get Book By ID
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(
            @PathVariable Long id) {

        return ResponseEntity.of(repo.findById(id));
    }

    // Update Book
    @PutMapping("/{id}")
    @Transactional
    public Book updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {

        Book book = repo.findByIdForUpdate(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found"));

        int borrowed = book.getTotalCopies()
                - book.getAvailableCopies();

        if (request.getTotalCopies() < borrowed) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Copies are already borrowed");
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setTotalCopies(request.getTotalCopies());

        book.setAvailableCopies(
                request.getTotalCopies() - borrowed);

        return repo.save(book);
    }

    // Delete Book
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id) {

        Book book = repo.findByIdForUpdate(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found"));

        if (!book.getTotalCopies()
                .equals(book.getAvailableCopies())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book is currently borrowed");
        }

        repo.delete(book);
        repo.flush();

        return ResponseEntity.noContent().build();
    }
}