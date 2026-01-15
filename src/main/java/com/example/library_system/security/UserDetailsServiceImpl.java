package com.example.library_system.security;

import com.example.library_system.entity.Admin;
import com.example.library_system.entity.Librarian;
import com.example.library_system.entity.Member;
import com.example.library_system.repository.AdminRepository;
import com.example.library_system.repository.LibrarianRepository;
import com.example.library_system.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private LibrarianRepository librarianRepository;
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find in Admin repository
        Admin admin = adminRepository.findByUsername(username).orElse(null);
        if (admin != null) {
            return User.builder()
                    .username(admin.getUsername())
                    .password(admin.getPassword())
                    .authorities("ROLE_ADMIN")
                    .build();
        }
        
        // Try to find in Librarian repository
        Librarian librarian = librarianRepository.findByUsername(username).orElse(null);
        if (librarian != null) {
            return User.builder()
                    .username(librarian.getUsername())
                    .password(librarian.getPassword())
                    .authorities("ROLE_LIBRARIAN")
                    .build();
        }
        
        // Try to find in Member repository
        Member member = memberRepository.findByUsername(username).orElse(null);
        if (member != null) {
            return User.builder()
                    .username(member.getUsername())
                    .password(member.getPassword())
                    .authorities("ROLE_MEMBER")
                    .build();
        }
        
        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}
