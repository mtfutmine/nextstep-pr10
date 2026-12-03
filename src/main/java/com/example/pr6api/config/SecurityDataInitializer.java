package com.example.pr6api.config;

import com.example.pr6api.entity.Role;
import com.example.pr6api.entity.User;
import com.example.pr6api.repository.RoleRepository;
import com.example.pr6api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class SecurityDataInitializer implements ApplicationRunner {

    private static final List<String> REQUIRED_ROLES = List.of("applicant", "employer", "admin");
    private static final Pattern BCRYPT_HASH = Pattern.compile("^\\$2[ayb]\\$\\d{2}\\$.{53}$");

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @Value("${app.security.admin-username:admin}")
    private String adminUsername;

    @Value("${app.security.admin-password}")
    private String adminPassword;

    public SecurityDataInitializer(RoleRepository roleRepository, UserRepository userRepository,
                                   PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate,
                                   DataSource dataSource) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        synchronizeIdentitySequence("roles");
        synchronizeIdentitySequence("users");
        REQUIRED_ROLES.forEach(this::ensureRoleExists);

        userRepository.findAll().stream()
                .filter(user -> !BCRYPT_HASH.matcher(user.getPassword()).matches())
                .forEach(user -> user.setPassword(passwordEncoder.encode(user.getPassword())));

        Role adminRole = roleRepository.findByNameIgnoreCase("admin").orElseThrow();
        User admin = userRepository.findByUsername(adminUsername).orElseGet(User::new);
        boolean adminChanged = admin.getId() == null;

        if (adminChanged) {
            admin.setUsername(adminUsername);
        }
        if (admin.getPassword() == null || !passwordEncoder.matches(adminPassword, admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(adminPassword));
            adminChanged = true;
        }
        if (admin.getRole() == null || !"admin".equalsIgnoreCase(admin.getRole().getName())) {
            admin.setRole(adminRole);
            adminChanged = true;
        }
        if (adminChanged) {
            userRepository.save(admin);
        }
    }

    private void ensureRoleExists(String name) {
        if (roleRepository.findByNameIgnoreCase(name).isEmpty()) {
            Role role = new Role();
            role.setName(name);
            roleRepository.save(role);
        }
    }

    private void synchronizeIdentitySequence(String tableName) {
        if (!isPostgreSql()) {
            return;
        }
        String sql = "SELECT setval(pg_get_serial_sequence('" + tableName + "', 'id'), "
                + "COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM " + tableName;
        jdbcTemplate.queryForObject(sql, Long.class);
    }

    private boolean isPostgreSql() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.getMetaData().getDatabaseProductName().toLowerCase().contains("postgresql");
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось определить тип базы данных", exception);
        }
    }
}
