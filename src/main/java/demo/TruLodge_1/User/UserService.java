package demo.TruLodge_1.User;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Register a new user
    public User registerUser(User user) {
        return userRepository.save(user);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

 // ✅ Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ Find user by ID
    public User findUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // ✅ Delete user by ID
    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }
}
