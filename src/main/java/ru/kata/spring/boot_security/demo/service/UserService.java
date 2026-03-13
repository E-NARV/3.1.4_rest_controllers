package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.dto.RoleDTO;
import ru.kata.spring.boot_security.demo.dto.UserFormDTO;
import ru.kata.spring.boot_security.demo.dto.UserReadDTO;
import ru.kata.spring.boot_security.demo.dto.UserWriteDTO;
import ru.kata.spring.boot_security.demo.models.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<UserReadDTO> getAllDTOs();
    List<RoleDTO> getAllRoleDTOs();

    UserFormDTO getCreateForm();
    UserFormDTO getEditForm(Long id);

    UserReadDTO getDTOById(Long id);

    UserReadDTO create(UserWriteDTO dto);
    UserReadDTO update(Long id, UserWriteDTO dto);

    void delete(Long id);
    Optional<User> findByUsername(String username);
}