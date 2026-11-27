package com.baqollak.services.impl;

import com.baqollak.dto.ProfileForm;
import com.baqollak.dto.SignupForm;
import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.exceptions.NotFoundException;
import com.baqollak.models.User;
import com.baqollak.repositories.UserRepository;
import com.baqollak.services.FileStorageService;
import com.baqollak.services.RelationService;
import com.baqollak.services.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RelationService relationService;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RelationService relationService,
                           FileStorageService fileStorageService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.relationService = relationService;
        this.fileStorageService = fileStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(SignupForm form) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ActionNotAllowedException("That username is taken - try another.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ActionNotAllowedException("That email already has an account - try logging in.");
        }
        String color = User.COLORS[ThreadLocalRandom.current().nextInt(User.COLORS.length)];
        User user = new User(form.getName().trim(), username, email, passwordEncoder.encode(form.getPassword()), color);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username);
    }

    @Override
    @Transactional(readOnly = true)
    public User getByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new NotFoundException("This account doesn't exist"));
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Override
    public User updateProfile(User user, ProfileForm form, MultipartFile avatar) {
        User managed = getById(user.getId());
        managed.setName(form.getName().trim());
        managed.setBio(clean(form.getBio()));
        managed.setLocation(clean(form.getLocation()));
        managed.setWebsite(clean(form.getWebsite()));
        if (form.getColor() != null && Arrays.asList(User.COLORS).contains(form.getColor())) {
            managed.setColor(form.getColor());
        }
        if (avatar != null && !avatar.isEmpty()) {
            fileStorageService.delete(managed.getAvatarPath());
            managed.setAvatarPath(fileStorageService.storeImage(avatar));
        } else if (form.isRemoveAvatar()) {
            fileStorageService.delete(managed.getAvatarPath());
            managed.setAvatarPath(null);
        }
        return managed;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> search(String query, User viewer) {
        String q = query.trim().replaceFirst("^@", "");
        if (q.isEmpty()) return List.of();
        return userRepository.search(q).stream()
                .filter(u -> viewer == null || !relationService.hasBlocked(u, viewer))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> suggestions(User viewer, int limit) {
        return userRepository.findAll().stream()
                .filter(u -> viewer == null || (!u.isSameAs(viewer)
                        && !relationService.isFollowing(viewer, u)
                        && !relationService.hasBlocked(viewer, u)
                        && !relationService.hasBlocked(u, viewer)))
                .sorted(Comparator.comparingLong(relationService::followerCount).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> everyoneVisibleTo(User viewer) {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> viewer == null || (!u.isSameAs(viewer) && !relationService.hasBlocked(u, viewer)))
                .toList();
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
