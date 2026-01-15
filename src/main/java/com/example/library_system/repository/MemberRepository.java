package com.example.library_system.repository;

import com.example.library_system.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    
    Optional<Member> findByUsername(String username);
    
    Optional<Member> findByEmail(String email);
    
    Optional<Member> findByStudentId(String studentId);
}
