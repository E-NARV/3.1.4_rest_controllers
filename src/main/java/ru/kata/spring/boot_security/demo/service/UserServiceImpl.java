package ru.kata.spring.boot_security.demo.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.dto.RoleDTO;
import ru.kata.spring.boot_security.demo.dto.UserFormDTO;
import ru.kata.spring.boot_security.demo.dto.UserReadDTO;
import ru.kata.spring.boot_security.demo.dto.UserWriteDTO;
import ru.kata.spring.boot_security.demo.mappers.RoleMapper;
import ru.kata.spring.boot_security.demo.mappers.UserMapper;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserDao userDao;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;

    public UserServiceImpl(UserDao userDao,
                           RoleService roleService,
                           PasswordEncoder passwordEncoder,
                           UserMapper userMapper,
                           RoleMapper roleMapper) {
        this.userDao = userDao;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public List<UserReadDTO> getAllDTOs() {
        return userDao.findAll()
                .stream()
                .map(userMapper::toReadDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoleDTO> getAllRoleDTOs() {
        return roleService.findAll()
                .stream()
                .map(roleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserFormDTO getCreateForm() {
        List<RoleDTO> roles = getAllRoleDTOs();
        return new UserFormDTO(null, roles);
    }

    @Override
    public UserFormDTO getEditForm(Long id) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id);
        }
        List<RoleDTO> roles = getAllRoleDTOs();
        return new UserFormDTO(userMapper.toReadDTO(user), roles);
    }

    @Override
    public UserReadDTO getDTOById(Long id) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id);
        }
        return userMapper.toReadDTO(user);
    }

    @Override
    @Transactional
    public UserReadDTO create(UserWriteDTO dto) {
        User user = userMapper.toEntity(dto);
        user.setRoles(resolveRoles(dto.getRoleIds()));

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        userDao.save(user);

        return userMapper.toReadDTO(user);
    }

    @Override
    @Transactional
    public UserReadDTO update(Long id, UserWriteDTO dto) {
        User old = userDao.findById(id);
        if (old == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id);
        }

        User user = userMapper.toEntity(dto);
        user.setId(id);
        user.setRoles(resolveRoles(dto.getRoleIds()));

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword(old.getPassword());
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        userDao.update(user);
        User updated = userDao.findById(id);
        return userMapper.toReadDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        boolean deleted = userDao.deleteById(id);
        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userDao.findByUsername(username);
    }

    private Set<Role> resolveRoles(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(roleService.findById(roleIds));
    }
}