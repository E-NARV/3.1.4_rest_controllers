package ru.kata.spring.boot_security.demo.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.dto.UserWriteDTO;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleService roleService;
    private final UserService userService;

    public DataInitializer(RoleService roleService, UserService userService) {
        this.roleService = roleService;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        // Создаём роли, если их нет
        Role adminRole = roleService.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleService.save(new Role("ROLE_ADMIN")));

        Role userRole = roleService.findByName("ROLE_USER")
                .orElseGet(() -> roleService.save(new Role("ROLE_USER")));

        // Создаём админа
        if (userService.findByUsername("admin@mail.ru").isEmpty()) {
            UserWriteDTO admin = new UserWriteDTO();
            admin.setUsername("admin@mail.ru");
            admin.setPassword("admin"); // Пароль закодируется в create()
            admin.setName("Admin");
            admin.setSurname("Adminov");
            admin.setAge(30);
            admin.setRoleIds(List.of(adminRole.getId(), userRole.getId()));

            userService.create(admin);
        }

        // Создаём юзера
        if (userService.findByUsername("user@mail.ru").isEmpty()) {
            UserWriteDTO user = new UserWriteDTO();
            user.setUsername("user@mail.ru");
            user.setPassword("user"); // Пароль закодируется в create()
            user.setName("User");
            user.setSurname("Userov");
            user.setAge(25);
            user.setRoleIds(List.of(userRole.getId()));

            userService.create(user);
        }
    }
}