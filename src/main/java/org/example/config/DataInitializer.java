package org.example.config;

import org.example.model.Role;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User("admin", passwordEncoder.encode("admin123"),
                    "Администратор Системы", "admin@kb.ru", "+7-900-000-0000", Role.ADMIN));

            userRepository.save(new User("constructor1", passwordEncoder.encode("pass123"),
                    "Иванов Иван Иванович", "ivanov@kb.ru", "+7-900-111-1111", Role.CONSTRUCTOR));

            userRepository.save(new User("constructor2", passwordEncoder.encode("pass123"),
                    "Петров Пётр Петрович", "petrov@kb.ru", "+7-900-222-2222", Role.CONSTRUCTOR));

            userRepository.save(new User("constructor3", passwordEncoder.encode("pass123"),
                    "Сидоров Сидор Сидорович", "sidorov@kb.ru", "+7-900-333-3333", Role.CONSTRUCTOR));

            userRepository.save(new User("customer1", passwordEncoder.encode("pass123"),
                    "Козлов Андрей Викторович", "kozlov@mail.ru", "+7-900-444-4444", Role.CUSTOMER));
        }
    }
}
