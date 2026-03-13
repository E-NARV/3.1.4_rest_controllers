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
@Transactional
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
    @Transactional(readOnly = true) // Транзакция только для чтения
    public List<UserReadDTO> getAllDTOs() {
        return userDao.findAll() // Получаем всех пользователей из БД
                .stream() // Преобразуем список в поток
                .map(userMapper::toReadDTO) // Преобразуем User -> UserReadDTO
                .collect(Collectors.toList()); // Собираем обратно в List
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> getAllRoleDTOs() {
        return roleService.findAll()
                .stream()
                .map(roleMapper::toDTO) // Role -> RoleDTO
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserFormDTO getCreateForm() {
        List<RoleDTO> roles = getAllRoleDTOs();
        return new UserFormDTO(null, roles); // user = null, потому что это форма создания
    }

    @Override
    @Transactional(readOnly = true)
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
    @Transactional(readOnly = true)
    public UserReadDTO getDTOById(Long id) {
        User user = userDao.findById(id); // Ищем Юзера
        if (user == null) { // Если не найден
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id); // Возвращаем 404
        }
        return userMapper.toReadDTO(user); // Преобразуем пользователя в DTO
    }

    @Override
    public UserReadDTO create(UserWriteDTO dto) {
        User user = userMapper.toEntity(dto); // DTO -> Entity
        user.setRoles(resolveRoles(dto.getRoleIds())); // Устанавливаем роли пользователей

        // Проверяем пароль
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        // Кодируем пароль перед сохранением
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        userDao.save(user); // Сохраняем пользователя в БД

        return userMapper.toReadDTO(user); // Возвращаем DTO
    }

    @Override
    public UserReadDTO update(Long id, UserWriteDTO dto) {
        User old = userDao.findById(id); // Получаем старого пользователя
        if (old == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id);
        }

        User user = userMapper.toEntity(dto);
        user.setId(id); // устанавливаем id (чтобы обновить существующего пользователя)
        user.setRoles(resolveRoles(dto.getRoleIds())); // Обновляем роли

        // Если пароль пустой - оставляем старый
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword(old.getPassword());
        } else { // Иначе - кодируем новый пароль
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        userDao.update(user); // Обновляем пользователя
        User updated = userDao.findById(id); // Заново получаем обновлённого пользователя
        return userMapper.toReadDTO(updated); // Возвращаем DTO
    }

    @Override
    public void delete(Long id) {
        boolean deleted = userDao.deleteById(id); // Пытаемся удалить пользователя
        if (!deleted) { // Если пользователь не найден
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "User not found: id = " + id);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userDao.findByUsername(username); // Ищем пользователя по username
    }

    // Вспомогательный метод для получения ролей по id
    private Set<Role> resolveRoles(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new HashSet<>(); // Если список пуст - возвращаем пустой Set
        }
        // Получаем роли по id через сервис ролей
        return new HashSet<>(roleService.findById(roleIds));
    }
}