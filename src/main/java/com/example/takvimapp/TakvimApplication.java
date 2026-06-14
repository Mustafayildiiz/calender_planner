package com.example.takvimapp;

import com.example.takvimapp.entity.Category;
import com.example.takvimapp.entity.User;
import com.example.takvimapp.repository.CategoryRepository;
import com.example.takvimapp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;

@SpringBootApplication
public class TakvimApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(TakvimApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(TakvimApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               CategoryRepository categoryRepository,
                               BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            // Admin kullanici yoksa olustur
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@takvimapp.com")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("Admin User")
                        .role(User.Role.ADMIN)
                        .enabled(true)
                        .createdAt(LocalDateTime.now())
                        .build();
                userRepository.save(admin);

                // Varsayilan kategoriler
                Category isCategory = Category.builder()
                        .name("Is")
                        .color("#3788d8")
                        .user(admin)
                        .createdAt(LocalDateTime.now())
                        .build();

                Category kisiselCategory = Category.builder()
                        .name("Kisisel")
                        .color("#28a745")
                        .user(admin)
                        .createdAt(LocalDateTime.now())
                        .build();

                Category toplantiCategory = Category.builder()
                        .name("Toplanti")
                        .color("#dc3545")
                        .user(admin)
                        .createdAt(LocalDateTime.now())
                        .build();

                categoryRepository.save(isCategory);
                categoryRepository.save(kisiselCategory);
                categoryRepository.save(toplantiCategory);

                System.out.println(">>> Varsayilan admin kullanici ve kategoriler olusturuldu.");
            }
        };
    }
}
