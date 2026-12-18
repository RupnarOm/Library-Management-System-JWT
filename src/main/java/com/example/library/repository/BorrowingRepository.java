package com.example.library.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.example.library.entity.Borrowing;

import jakarta.persistence.LockModeType;

public interface BorrowingRepository
        extends JpaRepository<Borrowing, Long> {

    boolean existsByUserIdAndBookIdAndReturnedFalse(
            Long userId, Long bookId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Borrowing b WHERE b.id = ?1")
    Optional<Borrowing> findByIdForUpdate(Long id);
}