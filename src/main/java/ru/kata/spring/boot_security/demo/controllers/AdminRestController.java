package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.dto.RoleDTO;
import ru.kata.spring.boot_security.demo.dto.UserFormDTO;
import ru.kata.spring.boot_security.demo.dto.UserReadDTO;
import ru.kata.spring.boot_security.demo.dto.UserWriteDTO;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final UserService userService;

    public AdminRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserReadDTO>> getUsers() {
        return ResponseEntity.ok(userService.getAllDTOs());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserReadDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getDTOById(id));
    }

    @GetMapping("/users/form")
    public ResponseEntity<UserFormDTO> getCreateForm() {
        return ResponseEntity.ok(userService.getCreateForm());
    }

    @GetMapping("/users/{id}/form")
    public ResponseEntity<UserFormDTO> getEditForm(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getEditForm(id));
    }

    @PostMapping("/users")
    public ResponseEntity<UserReadDTO> create(@RequestBody UserWriteDTO dto) {
        UserReadDTO created = userService.create(dto);
        return ResponseEntity
                .created(java.net.URI.create("/api/admin/users/" + created.getId()))
                .body(created);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserReadDTO> update(@PathVariable Long id, @RequestBody UserWriteDTO dto) {
        return ResponseEntity.ok(userService.update(id, dto));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RoleDTO>> getRoles() {
        return ResponseEntity.ok(userService.getAllRoleDTOs());
    }
}