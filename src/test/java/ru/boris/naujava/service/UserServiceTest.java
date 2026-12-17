package ru.boris.naujava.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.boris.naujava.entity.Role;
import ru.boris.naujava.entity.User;
import ru.boris.naujava.repository.UserRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    @Test void registrationStoresEncodedPasswordAndOnlyUserRole() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(repository.existsByUsername("alice")).thenReturn(false);
        when(encoder.encode("password123")).thenReturn("bcrypt-hash");
        when(repository.saveAndFlush(any(User.class))).thenAnswer(i -> i.getArgument(0));
        UserService service = new UserService(repository, encoder);
        User user = service.register(" alice ", "password123");
        assertEquals("alice", user.getUsername());
        assertEquals("bcrypt-hash", user.getPassword());
        assertEquals(java.util.Set.of(Role.USER), user.getRoles());
        verify(encoder).encode("password123");
    }

    @Test void registrationRejectsShortPassword() {
        UserService service = new UserService(mock(UserRepository.class), mock(PasswordEncoder.class));
        assertThrows(IllegalArgumentException.class, () -> service.register("alice", "123"));
    }

    @Test void registrationRejectsExistingLogin() {
        UserRepository repository = mock(UserRepository.class);
        when(repository.existsByUsername("alice")).thenReturn(true);
        UserService service = new UserService(repository, mock(PasswordEncoder.class));
        assertThrows(IllegalArgumentException.class, () -> service.register("alice", "password123"));
    }
}
