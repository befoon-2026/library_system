package com.example.library_system.service;

import com.example.library_system.dto.BookRequest;
import com.example.library_system.dto.BookResponse;
import com.example.library_system.entity.Book;
import com.example.library_system.exception.DuplicateResourceException;
import com.example.library_system.exception.ResourceNotFoundException;
import com.example.library_system.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {
    
    private final BookRepository bookRepository;
    
    @Autowired
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    public BookResponse createBook(BookRequest request) {
        // Check if ISBN already exists
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new DuplicateResourceException("Book with ISBN " + request.getIsbn() + " already exists");
        }
        
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublicationDate(request.getPublicationDate());
        book.setGenre(request.getGenre());
        book.setDescription(request.getDescription());
        book.setQuantity(request.getQuantity() != null ? request.getQuantity() : 0);
        
        Book savedBook = bookRepository.save(book);
        return convertToResponse(savedBook);
    }
    
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String title, String author) {
        List<Book> books;
        
        if (title != null && !title.trim().isEmpty() && author != null && !author.trim().isEmpty()) {
            books = bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(title, author);
        } else if (title != null && !title.trim().isEmpty()) {
            books = bookRepository.findByTitleContainingIgnoreCase(title);
        } else if (author != null && !author.trim().isEmpty()) {
            books = bookRepository.findByAuthorContainingIgnoreCase(author);
        } else {
            books = bookRepository.findAll();
        }
        
        return books.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
        return convertToResponse(book);
    }
    
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
        
        // Check if ISBN is being changed and if the new ISBN already exists
        if (!book.getIsbn().equals(request.getIsbn())) {
            if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
                throw new DuplicateResourceException("Book with ISBN " + request.getIsbn() + " already exists");
            }
        }
        
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublicationDate(request.getPublicationDate());
        book.setGenre(request.getGenre());
        book.setDescription(request.getDescription());
        book.setQuantity(request.getQuantity() != null ? request.getQuantity() : 0);
        
        Book updatedBook = bookRepository.save(book);
        return convertToResponse(updatedBook);
    }
    
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book", id);
        }
        bookRepository.deleteById(id);
    }
    
    private BookResponse convertToResponse(Book book) {
        BookResponse response = new BookResponse();
        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setAuthor(book.getAuthor());
        response.setIsbn(book.getIsbn());
        response.setPublicationDate(book.getPublicationDate());
        response.setGenre(book.getGenre());
        response.setDescription(book.getDescription());
        response.setQuantity(book.getQuantity());
        response.setCreatedAt(book.getCreatedAt());
        response.setUpdatedAt(book.getUpdatedAt());
        return response;
    }
}
