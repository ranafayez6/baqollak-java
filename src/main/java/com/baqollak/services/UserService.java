package com.baqollak.services;

import com.baqollak.dto.ProfileForm;
import com.baqollak.dto.SignupForm;
import com.baqollak.models.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User register(SignupForm form);

    Optional<User> findByUsername(String username);

    User getByUsername(String username);

    User getById(Long id);

    User updateProfile(User user, ProfileForm form, MultipartFile avatar);

    List<User> search(String query, User viewer);

    List<User> suggestions(User viewer, int limit);

    List<User> everyoneVisibleTo(User viewer);
}
