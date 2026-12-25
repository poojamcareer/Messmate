package com.messmate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Creates the FIRST admin account on a fresh server, from environment variables:
//   ADMIN_EMAIL, ADMIN_PASSWORD (and optionally ADMIN_NAME, ADMIN_EMPLOYEE_ID).
// It does nothing if those are not set, or if an admin already exists.
// The password is never written in the code or in Git.
@Component
@Order(2)
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String name;
    private final String employeeId;

    public AdminBootstrap(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.admin.email:}") String email,
                          @Value("${app.admin.password:}") String password,
                          @Value("${app.admin.name:Mess Admin}") String name,
                          @Value("${app.admin.employee-id:}") String employeeId) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.name = name;
        this.employeeId = employeeId;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        if (!userRepository.findByRole(Role.ADMIN).isEmpty()) {
            return;
        }

        PasswordPolicy.check(password);

        User admin = new User();
        admin.setName(name.trim());
        admin.setEmail(email.trim().toLowerCase());
        admin.setPassword(passwordEncoder.encode(password));
        admin.setEmployeeId(employeeId.isBlank() ? null : employeeId.trim());
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        admin.setPendingActivation(false);
        userRepository.save(admin);
    }
}
