package com.cursorpractice.app.config;

import com.cursorpractice.app.domain.entity.User;
import com.cursorpractice.app.domain.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("test")
public class TestDataConfig {

    @Bean
    CommandLineRunner seedTestUser(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                User user = new User();
                user.setEmail("admin@example.com");
                user.setPasswordHash("$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi");
                user.setDisplayName("管理者");
                user.setEnabled(true);
                userRepository.save(user);
            }
        };
    }
}
