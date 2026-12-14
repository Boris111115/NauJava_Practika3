package ru.boris.naujava.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.boris.naujava.entity.Role;
import ru.boris.naujava.entity.User;
import ru.boris.naujava.repository.UserRepository;
import java.util.Set;

@Component
public class AdminUserInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminUserInitializer(UserRepository users, PasswordEncoder encoder,
            @Value("${app.admin.username:admin}") String username,
            @Value("${app.admin.password:ChangeMe123!}") String password) {
        this.users = users; this.encoder = encoder; this.username = username; this.password = password;
    }

    @Override public void run(String... args) {
        if (password == null || password.length() < 8) throw new IllegalStateException("app.admin.password должен содержать не менее 8 символов");
        if (!users.existsByUsername(username)) {
            User admin = new User();
            admin.setUsername(username);
            admin.setPassword(encoder.encode(password));
            admin.setRoles(Set.of(Role.ADMIN));
            users.save(admin);
        }
    }
}
