package com.example.library_system.controller;

import com.example.library_system.dto.LibrarianRequest;
import com.example.library_system.dto.LibrarianResponse;
import com.example.library_system.service.LibrarianService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/librarians")
public class LibrarianController {
    
    private final LibrarianService librarianService;
    
    @Autowired
    public LibrarianController(LibrarianService librarianService) {
        this.librarianService = librarianService;
    }
    
    @PostMapping
    public ResponseEntity<LibrarianResponse> createLibrarian(@Valid @RequestBody LibrarianRequest request) {
        LibrarianResponse response = librarianService.createLibrarian(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<List<LibrarianResponse>> getAllLibrarians() {
        List<LibrarianResponse> librarians = librarianService.getAllLibrarians();
        return ResponseEntity.ok(librarians);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<LibrarianResponse> getLibrarianById(@PathVariable Long id) {
        LibrarianResponse response = librarianService.getLibrarianById(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LibrarianResponse> updateLibrarian(
            @PathVariable Long id,
            @Valid @RequestBody LibrarianRequest request) {
        LibrarianResponse response = librarianService.updateLibrarian(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLibrarian(@PathVariable Long id) {
        librarianService.deleteLibrarian(id);
        return ResponseEntity.noContent().build();
    }
}
