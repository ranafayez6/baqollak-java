package com.baqollak.services;

import com.baqollak.models.Post;
import com.baqollak.models.User;

import java.util.List;

public interface InteractionService {

    List<User> likersOf(Post post);

    List<User> repostersOf(Post post);

    boolean toggleLike(User user, Long postId);

    boolean toggleRepost(User user, Long postId);

    boolean toggleBookmark(User user, Long postId);

    void vote(User user, Long postId, Long optionId);
}
