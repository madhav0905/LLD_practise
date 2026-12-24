package moviebookingsystem.repository;

import moviebookingsystem.model.User;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    Optional<User> findById(String userId);

}
