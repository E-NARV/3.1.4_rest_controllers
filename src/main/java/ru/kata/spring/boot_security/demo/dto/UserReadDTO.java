package ru.kata.spring.boot_security.demo.dto;

import java.util.Set;

public class UserReadDTO {
    private Long id;
    private String name;
    private String username;
    private String surname;
    private Integer age;
    private Set<RoleDTO> roles;

    public UserReadDTO() { }

    public UserReadDTO(Long id, String name, String username, String surname, Integer age, Set<RoleDTO> roles) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.surname = surname;
        this.age = age;
        this.roles = roles;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public Set<RoleDTO> getRoles() { return roles; }
    public void setRoles(Set<RoleDTO> roles) { this.roles = roles; }
}