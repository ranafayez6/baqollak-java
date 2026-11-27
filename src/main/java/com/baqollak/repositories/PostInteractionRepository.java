package com.baqollak.repositories;

import com.baqollak.models.Post;
import com.baqollak.models.PostInteraction;
import com.baqollak.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface PostInteractionRepository<T extends PostInteraction> extends JpaRepository<T, Long> {

    boolean existsByUserAndPost(User user, Post post);

    Optional<T> findByUserAndPost(User user, Post post);

    long countByPost(Post post);

    List<T> findByPostOrderByCreatedAtDesc(Post post);

    List<T> findByUserOrderByCreatedAtDesc(User user);
}
