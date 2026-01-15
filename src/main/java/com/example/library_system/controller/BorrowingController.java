package com.example.library_system.controller;

import com.example.library_system.dto.BorrowRequest;
import com.example.library_system.dto.BorrowingResponse;
import com.example.library_system.dto.ReturnRequest;
import com.example.library_system.service.BorrowingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
public class BorrowingController {
    
    private final BorrowingService borrowingService;
    
    @Autowired
    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }
    
    @PostMapping("/borrow")
    public ResponseEntity<BorrowingResponse> borrowBook(@Valid @RequestBody BorrowRequest request) {
        BorrowingResponse response = borrowingService.borrowBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/return")
    public ResponseEntity<BorrowingResponse> returnBook(@Valid @RequestBody ReturnRequest request) {
        BorrowingResponse response = borrowingService.returnBook(request.getBorrowingId());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<BorrowingResponse>> getAllBorrowings(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Boolean activeOnly) {
        
        List<BorrowingResponse> borrowings;
        if (memberId != null) {
            borrowings = borrowingService.getBorrowingsByMember(memberId);
        } else if (activeOnly != null && activeOnly) {
            borrowings = borrowingService.getActiveBorrowings();
        } else {
            borrowings = borrowingService.getAllBorrowings();
        }
        return ResponseEntity.ok(borrowings);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BorrowingResponse> getBorrowingById(@PathVariable Long id) {
        BorrowingResponse response = borrowingService.getBorrowingById(id);
        return ResponseEntity.ok(response);
    }
}
