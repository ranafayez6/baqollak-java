package com.baqollak.repositories;

import com.baqollak.models.Post;
import com.baqollak.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findTop200ByReplyFalseOrderByCreatedAtDesc();

    List<Post> findByAuthorAndReplyFalseOrderByCreatedAtDesc(User author);

    List<Post> findByAuthorAndReplyTrueOrderByCreatedAtDesc(User author);

    List<Post> findByAuthorAndImagePathIsNotNullOrderByCreatedAtDesc(User author);

    List<Post> findByReplyToOrderByCreatedAtAsc(Post parent);

    List<Post> findByQuoteOfOrderByCreatedAtDesc(Post original);

    List<Post> findByTextContainingIgnoreCaseOrderByCreatedAtDesc(String text);

    List<Post> findByCreatedAtAfter(LocalDateTime since);

    long countByReplyTo(Post parent);

    long countByQuoteOf(Post original);

    long countByAuthorAndReplyFalse(User author);
}
