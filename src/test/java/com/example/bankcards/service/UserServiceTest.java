package com.example.bankcards.service;

import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.dto.UserStatusUpdateRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleName;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private CreateUserRequest createUserRequest;
    private Role userRole;

    @BeforeEach
    void setUp() {
        createUserRequest = new CreateUserRequest();
        createUserRequest.setUsername("user1");
        createUserRequest.setEmail("user1@test.com");
        createUserRequest.setPassword("123456");
        createUserRequest.setFirstName("Ivan");
        createUserRequest.setLastName("Ivanov");

        userRole = new Role();
        userRole.setName(RoleName.USER);
    }

    @Test
    void createUser_shouldCreateUserSuccessfully() {
        when(userRepository.existsByUsername("user1")).thenReturn(false);
        when(userRepository.existsByEmail("user1@test.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.USER)).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");

        User savedUser = new User();

        savedUser.setUsername("user1");
        savedUser.setEmail("user1@test.com");
        savedUser.setEnabled(true);
        savedUser.getRoles().add(userRole);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.createUser(createUserRequest);

        assertEquals("user1", response.getUsername());
        assertEquals("user1@test.com", response.getEmail());
        assertTrue(response.isEnabled());
        assertEquals(Set.of("USER"), response.getRoles());
    }

    @Test
    void createUser_shouldThrow_whenUsernameExists() {
        when(userRepository.existsByUsername("user1")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.createUser(createUserRequest));
    }

    @Test
    void createUser_shouldThrow_whenEmailExists() {
        when(userRepository.existsByUsername("user1")).thenReturn(false);
        when(userRepository.existsByEmail("user1@test.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.createUser(createUserRequest));
    }

    @Test
    void getAllUsers_shouldReturnPagedUsers() {
        User user = new User();

        user.setUsername("user1");
        user.setEmail("user1@test.com");
        user.setEnabled(true);
        user.getRoles().add(userRole);

        Page<User> page = new PageImpl<>(java.util.List.of(user));

        when(userRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<UserResponse> response = userService.getAllUsers(PageRequest.of(0, 10));

        assertEquals(1, response.getContent().size());
        assertEquals("user1", response.getContent().get(0).getUsername());
    }

    @Test
    void getUserById_shouldReturnUser() {
        UUID userId = UUID.randomUUID();
        User user = new User();

        user.setUsername("user1");
        user.setEmail("user1@test.com");
        user.setEnabled(true);
        user.getRoles().add(userRole);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(userId);

        assertEquals("user1", response.getUsername());
    }

    @Test
    void getUserById_shouldThrow_whenUserNotFound() {
        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.getUserById(userId));
    }

    @Test
    void updateUserEnabled_shouldUpdateFlag() {
        UUID userId = UUID.randomUUID();
        User user = new User();

        user.setEnabled(true);

        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(false);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.updateUserEnabled(userId, request);

        assertFalse(response.isEnabled());
    }

    @Test
    void deleteUser_shouldThrow_whenUserHasCards() {
        UUID userId = UUID.randomUUID();
        User user = new User();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cardRepository.existsByUserId(userId)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.deleteUser(userId));
    }

    @Test
    void deleteUser_shouldDeleteUser_whenNoCardsExist() {
        UUID userId = UUID.randomUUID();
        User user = new User();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cardRepository.existsByUserId(userId)).thenReturn(false);

        userService.deleteUser(userId);

        verify(userRepository).delete(user);
    }

    @Test
    void createUser_shouldThrow_whenUserRoleNotFound() {
        when(userRepository.existsByUsername("user1")).thenReturn(false);
        when(userRepository.existsByEmail("user1@test.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.USER)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.createUser(createUserRequest));
    }

    @Test
    void updateUserEnabled_shouldThrow_whenUserNotFound() {
        UUID userId = UUID.randomUUID();
        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(false);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.updateUserEnabled(userId, request));
    }

    @Test
    void deleteUser_shouldThrow_whenUserNotFound() {
        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.deleteUser(userId));
    }

    @Test
    void getAllUsers_shouldReturnEmptyPage() {
        when(userRepository.findAll(PageRequest.of(0, 10))).thenReturn(Page.empty());

        Page<UserResponse> response = userService.getAllUsers(PageRequest.of(0, 10));

        assertTrue(response.isEmpty());
    }

    @Test
    void updateUserEnabled_shouldCallSave() {
        UUID userId = UUID.randomUUID();
        User user = new User();

        user.setEnabled(true);

        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(false);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.updateUserEnabled(userId, request);

        verify(userRepository).save(user);
    }

    @Test
    void createUser_shouldEncodePassword() {
        when(userRepository.existsByUsername("user1")).thenReturn(false);
        when(userRepository.existsByEmail("user1@test.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.USER)).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");

        User savedUser = new User();

        savedUser.setUsername("user1");
        savedUser.setEmail("user1@test.com");
        savedUser.getRoles().add(userRole);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        userService.createUser(createUserRequest);

        verify(passwordEncoder).encode("123456");
    }

    @Test
    void createUser_shouldAssignUserRole() {
        when(userRepository.existsByUsername("user1")).thenReturn(false);
        when(userRepository.existsByEmail("user1@test.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.USER)).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        User savedUser = new User();

        savedUser.setUsername("user1");
        savedUser.setEmail("user1@test.com");
        savedUser.getRoles().add(userRole);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        userService.createUser(createUserRequest);

        verify(userRepository).save(captor.capture());

        User createdUser = captor.getValue();

        assertTrue(createdUser.getRoles().contains(userRole));
    }

}
