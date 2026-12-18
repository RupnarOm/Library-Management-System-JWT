package com.example.library.service;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.library.entity.Book;
import com.example.library.entity.Borrowing;
import com.example.library.entity.Role;
import com.example.library.entity.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowingRepository;
import com.example.library.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BorrowingService {

    private final UserRepository userRepo;
    private final BookRepository bookRepo;
    private final BorrowingRepository borrowingRepo;
    private final EntityManager entityManager;

    @Transactional
    public Map<String, Object> borrowBook(
            Long bookId, String email) {

        Book book = bookRepo.findByIdForUpdate(bookId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found"));

        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED));

        if (user.getRole() != Role.MEMBER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        if (borrowingRepo
                .existsByUserIdAndBookIdAndReturnedFalse(
                    user.getId(), bookId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book already borrowed");
        }

        if (book.getAvailableCopies() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No copies available");
        }

        book.setAvailableCopies(
                book.getAvailableCopies() - 1);

        bookRepo.save(book);

        Borrowing borrowing = new Borrowing();

        borrowing.setUser(user);
        borrowing.setBook(book);
        borrowing.setBorrowDate(LocalDateTime.now());
        borrowing.setReturned(false);

        borrowingRepo.save(borrowing);

        return Map.of(
                "message", "Book borrowed successfully",
                "borrowingId", borrowing.getId(),
                "bookId", bookId
        );
    }

    @Transactional
    public String returnBook(
            Long id, String email, boolean admin) {

        Borrowing borrowing =
                borrowingRepo.findByIdForUpdate(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Borrowing not found"));

        boolean owner = borrowing.getUser()
                .getEmail().equals(email);

        if (!owner && !admin) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot return another member's book");
        }

        if (borrowing.isReturned()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book already returned");
        }

        Book book = borrowing.getBook();

        entityManager.refresh(
                book, LockModeType.PESSIMISTIC_WRITE);

        book.setAvailableCopies(
                book.getAvailableCopies() + 1);

        borrowing.setReturned(true);
        borrowing.setReturnDate(LocalDateTime.now());

        bookRepo.save(book);
        borrowingRepo.save(borrowing);

        return "Book returned successfully";
    }
}