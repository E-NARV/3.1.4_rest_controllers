package ru.kata.spring.boot_security.demo.mappers;

import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.dto.RoleDTO;
import ru.kata.spring.boot_security.demo.models.Role;

@Component
public class RoleMapper {
    public RoleDTO toDTO(Role role) {
        return new RoleDTO(role.getId(), role.getName());
    }
}