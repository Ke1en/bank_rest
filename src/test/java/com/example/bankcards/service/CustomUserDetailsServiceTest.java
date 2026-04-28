package com.example.bankcards.service;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleName;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_shouldReturnUserDetails_whenUserExists() {
        Role role = new Role();

        role.setName(RoleName.ADMIN);

        User user = new User();

        user.setUsername("admin");
        user.setPasswordHash("encoded-password");
        user.setEnabled(true);
        user.getRoles().add(role);

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        assertEquals("admin", userDetails.getUsername());
        assertEquals("encoded-password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void loadUserByUsername_shouldThrow_whenUserDoesNotExist() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("admin")
        );
    }

    @Test
    void loadUserByUsername_shouldReturnUserWithoutAuthorities_whenUserHasNoRoles() {
        User user = new User();

        user.setUsername("user1");
        user.setPasswordHash("encoded-password");
        user.setEnabled(true);

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("user1");

        assertNotNull(userDetails);
        assertTrue(userDetails.getAuthorities().isEmpty());
    }

    @Test
    void loadUserByUsername_shouldMapMultipleRoles() {
        Role adminRole = new Role();

        adminRole.setName(RoleName.ADMIN);

        Role userRole = new Role();

        userRole.setName(RoleName.USER);

        User user = new User();

        user.setUsername("multi");
        user.setPasswordHash("encoded-password");
        user.setEnabled(true);
        user.getRoles().add(adminRole);
        user.getRoles().add(userRole);

        when(userRepository.findByUsername("multi")).thenReturn(Optional.of(user));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("multi");

        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void loadUserByUsername_shouldReturnDisabledUserDetails_whenUserDisabled() {
        User user = new User();

        user.setUsername("user1");
        user.setPasswordHash("encoded-password");
        user.setEnabled(false);

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("user1");

        assertFalse(userDetails.isEnabled());
    }

}
