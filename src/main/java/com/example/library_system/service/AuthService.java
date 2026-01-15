package com.example.library_system.service;

import com.example.library_system.dto.LoginRequest;
import com.example.library_system.dto.LoginResponse;
import com.example.library_system.entity.Admin;
import com.example.library_system.entity.Librarian;
import com.example.library_system.entity.Member;
import com.example.library_system.repository.AdminRepository;
import com.example.library_system.repository.LibrarianRepository;
import com.example.library_system.repository.MemberRepository;
import com.example.library_system.exception.InvalidCredentialsException;
import com.example.library_system.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    private final AdminRepository adminRepository;
    private final LibrarianRepository librarianRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    
    @Autowired
    public AuthService(AdminRepository adminRepository,
                      LibrarianRepository librarianRepository,
                      MemberRepository memberRepository,
                      PasswordEncoder passwordEncoder,
                      JwtTokenProvider tokenProvider) {
        this.adminRepository = adminRepository;
        this.librarianRepository = librarianRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }
    
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        
        // Try Admin
        Admin admin = adminRepository.findByUsername(username).orElse(null);
        if (admin != null && passwordEncoder.matches(password, admin.getPassword())) {
            String token = tokenProvider.generateToken(admin.getUsername(), "ADMIN", admin.getId());
            return new LoginResponse(token, "ADMIN", admin.getUsername(), admin.getId());
        }
        
        // Try Librarian
        Librarian librarian = librarianRepository.findByUsername(username).orElse(null);
        if (librarian != null && passwordEncoder.matches(password, librarian.getPassword())) {
            String token = tokenProvider.generateToken(librarian.getUsername(), "LIBRARIAN", librarian.getId());
            return new LoginResponse(token, "LIBRARIAN", librarian.getUsername(), librarian.getId());
        }
        
        // Try Member
        Member member = memberRepository.findByUsername(username).orElse(null);
        if (member != null && passwordEncoder.matches(password, member.getPassword())) {
            String token = tokenProvider.generateToken(member.getUsername(), "MEMBER", member.getId());
            return new LoginResponse(token, "MEMBER", member.getUsername(), member.getId());
        }
        
        throw new InvalidCredentialsException("Invalid username or password");
    }
}
