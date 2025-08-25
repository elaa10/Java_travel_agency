package ro.mpp2025.JWT;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.persistance.repository.ISoftUserRepository;

@Service
public class UserService {

    private final ISoftUserRepository userRepository;

    @Autowired
    public UserService(ISoftUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SoftUser findByUsernameAndPassword(String username, String password) {
        return userRepository.findByUsernameAndPassword(username, password);
    }
}

