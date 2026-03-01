package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.request.UserCreateRequest;
import kg.nurtelekom.qacloud.dto.request.UserUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.UserResponse;
import kg.nurtelekom.qacloud.model.User;

import java.util.List;

public interface UserService {
    User getByUsername(String username);

    User createAdminUserForClient(Long clientId, String username, String password);

    UserResponse createUser(UserCreateRequest request);

    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    List<UserResponse> getUsersByClientId(Long clientId);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
}
