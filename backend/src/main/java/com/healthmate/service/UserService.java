package com.healthmate.service;

import com.healthmate.dto.UpdateProfileRequest;
import com.healthmate.exception.ResourceNotFoundException;
import com.healthmate.model.User;
import com.healthmate.repository.UserRepository;
import com.healthmate.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User updateProfile(CustomUserDetails principal, UpdateProfileRequest request) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setProfileImageUrl(request.getProfileImageUrl());
        return userRepository.save(user);
    }
}
