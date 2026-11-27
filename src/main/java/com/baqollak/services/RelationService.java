package com.baqollak.services;

import com.baqollak.models.User;

import java.util.List;

public interface RelationService {

    void follow(User me, User other);

    void unfollow(User me, User other);

    void removeFollower(User me, User follower);

    void block(User me, User other);

    void unblock(User me, User other);

    void mute(User me, User other);

    void unmute(User me, User other);

    boolean isFollowing(User user, User target);

    boolean hasBlocked(User user, User target);

    boolean hasMuted(User user, User target);

    List<User> followersOf(User user);

    List<User> followingOf(User user);

    List<User> blockedBy(User user);

    List<User> mutedBy(User user);

    long followerCount(User user);

    long followingCount(User user);
}
