package com.jobtracker.config;

import com.jobtracker.model.AppUser;
import com.jobtracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminUserSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminUserSeeder(UserRepository users, PasswordEncoder encoder,
                           @Value("${app.admin.username}") String username,
                           @Value("${app.admin.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            users.save(new AppUser(username, encoder.encode(password), "USER"));
        }
    }
}