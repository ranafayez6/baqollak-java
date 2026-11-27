package com.baqollak.repositories;

import com.baqollak.models.Repost;

import java.util.List;

public interface RepostRepository extends PostInteractionRepository<Repost> {

    List<Repost> findTop200ByOrderByCreatedAtDesc();
}
