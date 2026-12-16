package app.service;

import app.dto.AuthResponse;
import app.dto.LoginRequest;
import app.dto.RegisterRequest;
import app.dto.UserDto;
import app.entity.Role;
import app.entity.User;
import app.exception.BadRequestException;
import app.exception.ConflictException;
import app.repository.UserRepository;
import app.security.JwtService;
import app.util.PhoneUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;
    private final DtoMapper mapper;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       CurrentUserService currentUserService, DtoMapper mapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String phone = PhoneUtil.normalize(request.getPhone());
        if (phone == null) {
            throw new BadRequestException("Enter a valid phone number, for example +7 701 234 56 78");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new ConflictException("This phone number is already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setPhone(phone);
        // BCrypt: a random salt is added and the result is hashed many times
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CLIENT);
        user.setMasterMode(false);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);

        return buildResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String phone = PhoneUtil.normalize(request.getPhone());
        if (phone == null) {
            throw new BadCredentialsException("Wrong phone number or password");
        }
        // Spring Security loads the user and checks the password with BCryptPasswordEncoder.matches()
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(phone, request.getPassword()));
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new BadCredentialsException("Wrong phone number or password"));
        return buildResponse(user);
    }

    @Transactional(readOnly = true)
    public UserDto me() {
        return mapper.toUserDto(currentUserService.get());
    }

    private AuthResponse buildResponse(User user) {
        AuthResponse response = new AuthResponse();
        response.setToken(jwtService.generateToken(user.getPhone()));
        response.setUser(mapper.toUserDto(user));
        return response;
    }
}
