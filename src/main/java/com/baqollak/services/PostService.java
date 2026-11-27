package com.baqollak.services;

import com.baqollak.dto.PostForm;
import com.baqollak.models.Post;
import com.baqollak.models.User;
import org.springframework.web.multipart.MultipartFile;

public interface PostService {

    Post create(User author, PostForm form, MultipartFile image);

    Post getById(Long id);

    Post getVisible(Long id, User viewer);

    void delete(User user, Long postId);

    boolean togglePin(User user, Long postId);
}
