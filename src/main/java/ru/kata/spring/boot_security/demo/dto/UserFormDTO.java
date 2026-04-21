package ru.kata.spring.boot_security.demo.dto;

import java.util.List;

public class UserFormDTO {
    private UserReadDTO user;
    private List<RoleDTO> roles;

    public UserFormDTO() { }

    public UserFormDTO(UserReadDTO user, List<RoleDTO> roles) {
        this.user = user;
        this.roles = roles;
    }

    public UserReadDTO getUser() { return user; }
    public void setUser(UserReadDTO user) { this.user = user; }

    public List<RoleDTO> getRoles() { return roles; }
    public void setRoles(List<RoleDTO> roles) { this.roles = roles; }
}