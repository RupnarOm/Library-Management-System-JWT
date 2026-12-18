package com.example.library.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.library.service.BorrowingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService service;

    @PostMapping("/{bookId}")
    public ResponseEntity<Map<String, Object>> borrowBook(
            @PathVariable Long bookId,
            Authentication auth) {

        return ResponseEntity.status(201)
                .body(service.borrowBook(
                        bookId, auth.getName()));
    }

    @PatchMapping("/{id}/return")
    public String returnBook(
            @PathVariable Long id,
            Authentication auth) {

        boolean admin = auth.getAuthorities()
                .stream()
                .anyMatch(a ->
                    a.getAuthority().equals("SCOPE_ADMIN"));

        return service.returnBook(
                id, auth.getName(), admin);
    }
}