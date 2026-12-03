package com.goodsmanagement.service;

import com.goodsmanagement.model.AppUser;
import com.goodsmanagement.repository.AppUserRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Loads active {@link AppUser} accounts for Spring Security authentication.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public AppUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser appUser = appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        boolean active = "Active".equalsIgnoreCase(appUser.getStatus());
        String roleName = "ROLE_" + appUser.getUserRole().toUpperCase();

        return User.builder()
                .username(appUser.getEmail())
                .password(appUser.getPassword())
                .disabled(!active)
                .authorities(List.of(new SimpleGrantedAuthority(roleName)))
                .build();
    }
}
