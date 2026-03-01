package kg.nurtelekom.qacloud.repository;

import kg.nurtelekom.qacloud.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    Optional<User> findById(Long id);

    List<User> findAll();

    List<User> findByClientId(Long clientId);

    Long create(User user);

    void update(Long id, User user);

    void deleteById(Long id);

    void hardDeleteByClientId(Long clientId);

    boolean existsByUsername(String username);
}
