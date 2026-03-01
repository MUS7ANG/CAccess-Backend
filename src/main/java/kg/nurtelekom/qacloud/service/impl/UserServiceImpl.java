package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.dto.request.UserCreateRequest;
import kg.nurtelekom.qacloud.dto.request.UserUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.UserResponse;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.enums.UserStatus;
import kg.nurtelekom.qacloud.exception.UserNotFoundException;
import kg.nurtelekom.qacloud.mapper.UserMapper;
import kg.nurtelekom.qacloud.model.User;
import kg.nurtelekom.qacloud.repository.UserRepository;
import kg.nurtelekom.qacloud.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public User getByUsername(String username) {

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Пользователь с username: %s не найден".formatted(username)));
    }

    @Override
    public User createAdminUserForClient(Long clientId, String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.ADMIN);
        user.setStatus(UserStatus.ACTIVE);
        user.setClientId(clientId);
        userRepository.create(user);

        return user;
    }

    @Override
    public UserResponse createUser(UserCreateRequest request) {

        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .clientId(request.clientId())
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Long id = userRepository.create(user);
        user.setId(id);

        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с ID %d не найден".formatted(id)));
        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersByClientId(Long clientId) {

        return userRepository.findByClientId(clientId)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с ID %d не найден".formatted(id)));

        if (request.username() != null && !request.username().equals(existingUser.getUsername())) {
            if (userRepository.existsByUsername(request.username())) {
                throw new IllegalArgumentException("Пользователь с таким именем уже существует");
            }
            existingUser.setUsername(request.username());
        }

        if (request.password() != null) {
            existingUser.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.role() != null) {
            existingUser.setRole(request.role());
        }

        if (request.status() != null) {
            existingUser.setStatus(request.status());
        }

        if (request.clientId() != null) {
            existingUser.setClientId(request.clientId());
        }

        existingUser.setUpdatedAt(LocalDateTime.now());
        userRepository.update(id, existingUser);

        return userMapper.toResponse(existingUser);
    }

    @Override
    public void deleteUser(Long id) {

        if (userRepository.findById(id).isEmpty()) {
            throw new UserNotFoundException("Пользователь с ID %d не найден".formatted(id));
        }
        userRepository.deleteById(id);
    }
}
