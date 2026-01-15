package com.example.library_system.service;

import com.example.library_system.dto.MemberRequest;
import com.example.library_system.dto.MemberResponse;
import com.example.library_system.entity.Member;
import com.example.library_system.exception.DuplicateResourceException;
import com.example.library_system.exception.ResourceNotFoundException;
import com.example.library_system.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MemberService {
    
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public MemberResponse createMember(MemberRequest request) {
        // Check if username already exists
        if (memberRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException("Member with username " + request.getUsername() + " already exists");
        }
        
        // Check if email already exists
        if (memberRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Member with email " + request.getEmail() + " already exists");
        }
        
        // Auto-generate student ID if not provided
        String studentId = request.getStudentId();
        if (studentId == null || studentId.trim().isEmpty()) {
            studentId = generateStudentId();
        }
        
        // Check if student ID already exists (in case it was provided)
        if (memberRepository.findByStudentId(studentId).isPresent()) {
            throw new DuplicateResourceException("Member with student ID " + studentId + " already exists");
        }
        
        Member member = new Member();
        member.setUsername(request.getUsername());
        member.setEmail(request.getEmail());
        member.setPassword(passwordEncoder.encode(request.getPassword()));
        member.setFullName(request.getFullName());
        member.setStudentId(studentId);
        member.setPhone(request.getPhone());
        member.setAddress(request.getAddress());
        
        Member savedMember = memberRepository.save(member);
        return convertToResponse(savedMember);
    }
    
    private String generateStudentId() {
        // Get all members to find the highest student ID number
        List<Member> allMembers = memberRepository.findAll();
        
        int maxNumber = 100; // Start from 101 (stu101)
        
        for (Member member : allMembers) {
            String studentId = member.getStudentId();
            if (studentId != null && studentId.startsWith("stu")) {
                try {
                    // Extract number from "stu101" format
                    String numberPart = studentId.substring(3); // Remove "stu" prefix
                    int number = Integer.parseInt(numberPart);
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException e) {
                    // Skip invalid formats
                }
            }
        }
        
        // Generate next student ID
        int nextNumber = maxNumber + 1;
        return "stu" + nextNumber;
    }
    
    @Transactional(readOnly = true)
    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));
        return convertToResponse(member);
    }
    
    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));
        
        // Check if username is being changed and if the new username already exists
        if (!member.getUsername().equals(request.getUsername())) {
            if (memberRepository.findByUsername(request.getUsername()).isPresent()) {
                throw new DuplicateResourceException("Member with username " + request.getUsername() + " already exists");
            }
        }
        
        // Check if email is being changed and if the new email already exists
        if (!member.getEmail().equals(request.getEmail())) {
            if (memberRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new DuplicateResourceException("Member with email " + request.getEmail() + " already exists");
            }
        }
        
        // Student ID should not be changed during update - keep existing one
        // If studentId is provided in request and different, validate it
        if (request.getStudentId() != null && !request.getStudentId().trim().isEmpty()) {
            if (!member.getStudentId().equals(request.getStudentId())) {
                if (memberRepository.findByStudentId(request.getStudentId()).isPresent()) {
                    throw new DuplicateResourceException("Member with student ID " + request.getStudentId() + " already exists");
                }
                member.setStudentId(request.getStudentId());
            }
        }
        // If studentId is not provided or empty, keep the existing one
        
        member.setUsername(request.getUsername());
        member.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            member.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        member.setFullName(request.getFullName());
        member.setPhone(request.getPhone());
        member.setAddress(request.getAddress());
        
        Member updatedMember = memberRepository.save(member);
        return convertToResponse(updatedMember);
    }
    
    public void deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new ResourceNotFoundException("Member", id);
        }
        memberRepository.deleteById(id);
    }
    
    private MemberResponse convertToResponse(Member member) {
        MemberResponse response = new MemberResponse();
        response.setId(member.getId());
        response.setUsername(member.getUsername());
        response.setEmail(member.getEmail());
        response.setFullName(member.getFullName());
        response.setStudentId(member.getStudentId());
        response.setPhone(member.getPhone());
        response.setAddress(member.getAddress());
        response.setCreatedAt(member.getCreatedAt());
        response.setUpdatedAt(member.getUpdatedAt());
        return response;
    }
}
