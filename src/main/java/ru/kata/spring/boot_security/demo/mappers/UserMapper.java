package ru.kata.spring.boot_security.demo.mappers;

import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.dto.UserReadDTO;
import ru.kata.spring.boot_security.demo.dto.UserWriteDTO;
import ru.kata.spring.boot_security.demo.models.User;

import java.util.stream.Collectors;

@Component
public class UserMapper {
    private final RoleMapper roleMapper;

    public UserMapper(RoleMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    public UserReadDTO toReadDTO(User user) {
        return new UserReadDTO(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getSurname(),
                user.getAge(),
                user.getRoles().stream()
                        .map(roleMapper::toDTO)
                        .collect(Collectors.toSet())
        );
    }

    public User toEntity(UserWriteDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setName(dto.getName());
        user.setSurname(dto.getSurname());
        user.setAge(dto.getAge());
        return user;
    }
}