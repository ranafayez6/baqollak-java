package com.baqollak.services.impl;

import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.models.Block;
import com.baqollak.models.Follow;
import com.baqollak.models.Mute;
import com.baqollak.models.User;
import com.baqollak.models.UserRelation;
import com.baqollak.models.enums.NotificationType;
import com.baqollak.repositories.BlockRepository;
import com.baqollak.repositories.FollowRepository;
import com.baqollak.repositories.MuteRepository;
import com.baqollak.services.NotificationService;
import com.baqollak.services.RelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("relationService")
@Transactional
public class RelationServiceImpl implements RelationService {

    private final FollowRepository followRepository;
    private final BlockRepository blockRepository;
    private final MuteRepository muteRepository;
    private final NotificationService notificationService;

    public RelationServiceImpl(FollowRepository followRepository, BlockRepository blockRepository,
                               MuteRepository muteRepository, NotificationService notificationService) {
        this.followRepository = followRepository;
        this.blockRepository = blockRepository;
        this.muteRepository = muteRepository;
        this.notificationService = notificationService;
    }

    @Override
    public void follow(User me, User other) {
        ensureDifferent(me, other);
        if (hasBlocked(me, other) || hasBlocked(other, me)) {
            throw new ActionNotAllowedException("You can't follow this account.");
        }
        if (!isFollowing(me, other)) {
            followRepository.save(new Follow(me, other));
            notificationService.notify(other, me, NotificationType.FOLLOW, null);
        }
    }

    @Override
    public void unfollow(User me, User other) {
        followRepository.findByUserAndTarget(me, other).ifPresent(followRepository::delete);
    }

    @Override
    public void removeFollower(User me, User follower) {
        followRepository.findByUserAndTarget(follower, me).ifPresent(followRepository::delete);
    }

    @Override
    public void block(User me, User other) {
        ensureDifferent(me, other);
        if (!hasBlocked(me, other)) {
            blockRepository.save(new Block(me, other));
        }
        unfollow(me, other);
        removeFollower(me, other);
    }

    @Override
    public void unblock(User me, User other) {
        blockRepository.findByUserAndTarget(me, other).ifPresent(blockRepository::delete);
    }

    @Override
    public void mute(User me, User other) {
        ensureDifferent(me, other);
        if (!hasMuted(me, other)) {
            muteRepository.save(new Mute(me, other));
        }
    }

    @Override
    public void unmute(User me, User other) {
        muteRepository.findByUserAndTarget(me, other).ifPresent(muteRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFollowing(User user, User target) {
        return user != null && target != null && followRepository.existsByUserAndTarget(user, target);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasBlocked(User user, User target) {
        return user != null && target != null && blockRepository.existsByUserAndTarget(user, target);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasMuted(User user, User target) {
        return user != null && target != null && muteRepository.existsByUserAndTarget(user, target);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> followersOf(User user) {
        return followRepository.findByTargetOrderByCreatedAtDesc(user).stream().map(UserRelation::getUser).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> followingOf(User user) {
        return followRepository.findByUserOrderByCreatedAtDesc(user).stream().map(UserRelation::getTarget).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> blockedBy(User user) {
        return blockRepository.findByUserOrderByCreatedAtDesc(user).stream().map(UserRelation::getTarget).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> mutedBy(User user) {
        return muteRepository.findByUserOrderByCreatedAtDesc(user).stream().map(UserRelation::getTarget).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long followerCount(User user) {
        return followRepository.countByTarget(user);
    }

    @Override
    @Transactional(readOnly = true)
    public long followingCount(User user) {
        return followRepository.countByUser(user);
    }

    private void ensureDifferent(User me, User other) {
        if (me.isSameAs(other)) {
            throw new ActionNotAllowedException("You can't do that to yourself.");
        }
    }
}
