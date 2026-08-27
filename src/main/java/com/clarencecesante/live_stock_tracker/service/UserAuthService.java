package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.dto.UserCreationRequest;
import com.clarencecesante.live_stock_tracker.dto.UserResponse;
import com.clarencecesante.live_stock_tracker.model.User;
import com.clarencecesante.live_stock_tracker.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserAuthService {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    UserAuthService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse parseToUserResponse(User user){
        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }

    @Transactional
    public UserResponse saveUserCredentials(UserCreationRequest request){
        User user = new User();
        user.setUsername(request.getUsername());

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        user.setPasswordHash(encodedPassword);
        user.setCreatedAt(LocalDateTime.now());
        user.setEnabled((short) 1);

        User savedUser = userRepository.save(user);

        return parseToUserResponse(savedUser);
    }
}
