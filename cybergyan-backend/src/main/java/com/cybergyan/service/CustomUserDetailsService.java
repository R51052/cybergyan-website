
package com.cybergyan.service;

import java.util.Locale;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cybergyan.model.Admin;
import com.cybergyan.repository.AdminRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    public CustomUserDetailsService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Admin not found"));

        if (!admin.isActive()) {
            throw new UsernameNotFoundException("Admin account is disabled");
        }

        String role = admin.getRole().toUpperCase(Locale.ROOT);

        String authority = role.startsWith("ROLE_")
                ? role
                : "ROLE_" + role;

        return User.builder()
                .username(admin.getUsername())
                .password(admin.getPassword())
                .authorities(new SimpleGrantedAuthority(authority))
                .build();
    }
}
