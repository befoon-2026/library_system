package com.example.library_system.repository;

import com.example.library_system.entity.Librarian;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LibrarianRepository extends JpaRepository<Librarian, Long> {
    
    Optional<Librarian> findByUsername(String username);
    
    Optional<Librarian> findByEmail(String email);
}
