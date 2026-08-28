package com.oceanhazard.service;

import com.oceanhazard.dto.UserDto;
import com.oceanhazard.entity.User;
import com.oceanhazard.exception.ResourceNotFoundException;
import com.oceanhazard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthService authService;

    public Page<UserDto.UserResponse> getAllUsers(String search, String role, Pageable pageable) {
        User.Role roleEnum = null;
        if (role != null && !role.isBlank()) {
            try { roleEnum = User.Role.valueOf(role.toUpperCase()); } catch (Exception ignored) {}
        }
        return userRepository.findWithFilters(search, roleEnum, pageable)
                .map(authService::mapToResponse);
    }

    public UserDto.UserResponse getUserById(Long id) {
        return authService.mapToResponse(findById(id));
    }

    @Transactional
    public UserDto.UserResponse updateUser(Long id, UserDto.UpdateRequest request) {
        User user = findById(id);
        if (request.getName() != null) user.setName(request.getName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        return authService.mapToResponse(userRepository.save(user));
    }

    @Transactional
    public UserDto.UserResponse toggleStatus(Long id) {
        User user = findById(id);
        user.setActive(!user.isActive());
        return authService.mapToResponse(userRepository.save(user));
    }

    @Transactional
    public UserDto.UserResponse changeRole(Long id, String role) {
        User user = findById(id);
        user.setRole(User.Role.valueOf(role.toUpperCase()));
        return authService.mapToResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.delete(findById(id));
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
