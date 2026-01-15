package com.example.library_system.repository;

import com.example.library_system.entity.Borrowing;
import com.example.library_system.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    
    List<Borrowing> findByMember(Member member);
    
    List<Borrowing> findByMemberId(Long memberId);
    
    List<Borrowing> findByStatus(Borrowing.BorrowingStatus status);
    
    Optional<Borrowing> findByIdAndMemberId(Long id, Long memberId);
    
    List<Borrowing> findByMemberIdAndStatus(Long memberId, Borrowing.BorrowingStatus status);
}
