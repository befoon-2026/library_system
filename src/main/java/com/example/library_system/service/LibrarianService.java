package com.example.library_system.service;

import com.example.library_system.dto.LibrarianRequest;
import com.example.library_system.dto.LibrarianResponse;
import com.example.library_system.entity.Librarian;
import com.example.library_system.exception.DuplicateResourceException;
import com.example.library_system.exception.ResourceNotFoundException;
import com.example.library_system.repository.LibrarianRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LibrarianService {
    
    private final LibrarianRepository librarianRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public LibrarianService(LibrarianRepository librarianRepository, PasswordEncoder passwordEncoder) {
        this.librarianRepository = librarianRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public LibrarianResponse createLibrarian(LibrarianRequest request) {
        // Check if username already exists
        if (librarianRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException("Librarian with username " + request.getUsername() + " already exists");
        }
        
        // Check if email already exists
        if (librarianRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Librarian with email " + request.getEmail() + " already exists");
        }
        
        Librarian librarian = new Librarian();
        librarian.setUsername(request.getUsername());
        librarian.setEmail(request.getEmail());
        librarian.setPassword(passwordEncoder.encode(request.getPassword()));
        librarian.setFullName(request.getFullName());
        librarian.setPhone(request.getPhone());
        
        Librarian savedLibrarian = librarianRepository.save(librarian);
        return convertToResponse(savedLibrarian);
    }
    
    @Transactional(readOnly = true)
    public List<LibrarianResponse> getAllLibrarians() {
        return librarianRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public LibrarianResponse getLibrarianById(Long id) {
        Librarian librarian = librarianRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Librarian", id));
        return convertToResponse(librarian);
    }
    
    public LibrarianResponse updateLibrarian(Long id, LibrarianRequest request) {
        Librarian librarian = librarianRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Librarian", id));
        
        // Check if username is being changed and if the new username already exists
        if (!librarian.getUsername().equals(request.getUsername())) {
            if (librarianRepository.findByUsername(request.getUsername()).isPresent()) {
                throw new DuplicateResourceException("Librarian with username " + request.getUsername() + " already exists");
            }
        }
        
        // Check if email is being changed and if the new email already exists
        if (!librarian.getEmail().equals(request.getEmail())) {
            if (librarianRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new DuplicateResourceException("Librarian with email " + request.getEmail() + " already exists");
            }
        }
        
        librarian.setUsername(request.getUsername());
        librarian.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            librarian.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        librarian.setFullName(request.getFullName());
        librarian.setPhone(request.getPhone());
        
        Librarian updatedLibrarian = librarianRepository.save(librarian);
        return convertToResponse(updatedLibrarian);
    }
    
    public void deleteLibrarian(Long id) {
        if (!librarianRepository.existsById(id)) {
            throw new ResourceNotFoundException("Librarian", id);
        }
        librarianRepository.deleteById(id);
    }
    
    private LibrarianResponse convertToResponse(Librarian librarian) {
        LibrarianResponse response = new LibrarianResponse();
        response.setId(librarian.getId());
        response.setUsername(librarian.getUsername());
        response.setEmail(librarian.getEmail());
        response.setFullName(librarian.getFullName());
        response.setPhone(librarian.getPhone());
        response.setCreatedAt(librarian.getCreatedAt());
        response.setUpdatedAt(librarian.getUpdatedAt());
        return response;
    }
}
