package app.service;

import app.entity.User;
import app.exception.NotFoundException;
import app.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

// Gives the logged-in user (Spring Security keeps the phone from the JWT in the SecurityContext)
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new NotFoundException("User not found");
        }
        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
