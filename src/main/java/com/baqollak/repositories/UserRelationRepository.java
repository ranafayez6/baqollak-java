package com.baqollak.repositories;

import com.baqollak.models.User;
import com.baqollak.models.UserRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface UserRelationRepository<T extends UserRelation> extends JpaRepository<T, Long> {

    boolean existsByUserAndTarget(User user, User target);

    Optional<T> findByUserAndTarget(User user, User target);

    List<T> findByUserOrderByCreatedAtDesc(User user);

    List<T> findByTargetOrderByCreatedAtDesc(User target);

    long countByUser(User user);

    long countByTarget(User target);
}
