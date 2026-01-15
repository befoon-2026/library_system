package com.example.library_system.service;

import com.example.library_system.dto.BorrowRequest;
import com.example.library_system.dto.BorrowingResponse;
import com.example.library_system.entity.Book;
import com.example.library_system.entity.Borrowing;
import com.example.library_system.entity.Member;
import com.example.library_system.exception.BookAlreadyBorrowedException;
import com.example.library_system.exception.BookAlreadyReturnedException;
import com.example.library_system.exception.BookNotAvailableException;
import com.example.library_system.exception.ResourceNotFoundException;
import com.example.library_system.repository.BookRepository;
import com.example.library_system.repository.BorrowingRepository;
import com.example.library_system.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BorrowingService {
    
    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    
    @Autowired
    public BorrowingService(BorrowingRepository borrowingRepository,
                           BookRepository bookRepository,
                           MemberRepository memberRepository) {
        this.borrowingRepository = borrowingRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }
    
    public BorrowingResponse borrowBook(BorrowRequest request) {
        // Find book
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", request.getBookId()));
        
        // Check if book is available
        if (book.getQuantity() <= 0) {
            throw new BookNotAvailableException("Book is not available. No copies in stock.");
        }
        
        // Find member
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member", request.getMemberId()));
        
        // Check if member already has this book borrowed and not returned
        List<Borrowing> activeBorrowings = borrowingRepository.findByMemberIdAndStatus(
                request.getMemberId(), Borrowing.BorrowingStatus.BORROWED);
        boolean alreadyBorrowed = activeBorrowings.stream()
                .anyMatch(b -> b.getBook().getId().equals(request.getBookId()));
        
        if (alreadyBorrowed) {
            throw new BookAlreadyBorrowedException("Member has already borrowed this book and not returned it yet.");
        }
        
        // Create borrowing record
        Borrowing borrowing = new Borrowing();
        borrowing.setBook(book);
        borrowing.setMember(member);
        borrowing.setBorrowDate(LocalDate.now());
        borrowing.setDueDate(LocalDate.now().plusDays(request.getDaysToBorrow()));
        borrowing.setStatus(Borrowing.BorrowingStatus.BORROWED);
        
        // Reduce book quantity
        book.setQuantity(book.getQuantity() - 1);
        bookRepository.save(book);
        
        Borrowing savedBorrowing = borrowingRepository.save(borrowing);
        return convertToResponse(savedBorrowing);
    }
    
    public BorrowingResponse returnBook(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing", borrowingId));
        
        if (borrowing.getStatus() == Borrowing.BorrowingStatus.RETURNED) {
            throw new BookAlreadyReturnedException("This book has already been returned.");
        }
        
        // Update borrowing record
        borrowing.setReturnDate(LocalDate.now());
        borrowing.setStatus(Borrowing.BorrowingStatus.RETURNED);
        
        // Increase book quantity
        Book book = borrowing.getBook();
        book.setQuantity(book.getQuantity() + 1);
        bookRepository.save(book);
        
        Borrowing updatedBorrowing = borrowingRepository.save(borrowing);
        return convertToResponse(updatedBorrowing);
    }
    
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getAllBorrowings() {
        return borrowingRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getBorrowingsByMember(Long memberId) {
        return borrowingRepository.findByMemberId(memberId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getActiveBorrowings() {
        return borrowingRepository.findByStatus(Borrowing.BorrowingStatus.BORROWED).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BorrowingResponse getBorrowingById(Long id) {
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing", id));
        return convertToResponse(borrowing);
    }
    
    private BorrowingResponse convertToResponse(Borrowing borrowing) {
        BorrowingResponse response = new BorrowingResponse();
        response.setId(borrowing.getId());
        response.setBookId(borrowing.getBook().getId());
        response.setBookTitle(borrowing.getBook().getTitle());
        response.setBookIsbn(borrowing.getBook().getIsbn());
        response.setMemberId(borrowing.getMember().getId());
        response.setMemberName(borrowing.getMember().getFullName());
        response.setStudentId(borrowing.getMember().getStudentId());
        response.setBorrowDate(borrowing.getBorrowDate());
        response.setDueDate(borrowing.getDueDate());
        response.setReturnDate(borrowing.getReturnDate());
        response.setStatus(borrowing.getStatus());
        response.setCreatedAt(borrowing.getCreatedAt());
        response.setUpdatedAt(borrowing.getUpdatedAt());
        return response;
    }
}
