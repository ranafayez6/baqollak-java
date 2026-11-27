package com.baqollak.services.impl;

import com.baqollak.models.Post;
import com.baqollak.models.User;
import com.baqollak.services.PrivacyService;
import com.baqollak.services.RelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PrivacyServiceImpl implements PrivacyService {

    private final RelationService relationService;

    public PrivacyServiceImpl(RelationService relationService) {
        this.relationService = relationService;
    }

    @Override
    public boolean canView(Post post, User viewer) {
        return whyHidden(post, viewer) == null;
    }

    @Override
    public boolean isHiddenFromFeed(User author, User viewer) {
        if (viewer == null || author.isSameAs(viewer)) return false;
        return relationService.hasMuted(viewer, author)
                || relationService.hasBlocked(viewer, author)
                || relationService.hasBlocked(author, viewer);
    }

    @Override
    public String whyHidden(Post post, User viewer) {
        if (post == null) return "This post doesn't exist.";
        User author = post.getAuthor();
        if (viewer != null && relationService.hasBlocked(viewer, author)) {
            return "You blocked the author of this post.";
        }
        if (viewer != null && relationService.hasBlocked(author, viewer)) {
            return "The author of this post blocked you.";
        }
        if (post.isFollowersOnly() && !author.isSameAs(viewer) && !relationService.isFollowing(viewer, author)) {
            return "This post is for followers only. Follow @" + author.getUsername() + " to see it.";
        }
        return null;
    }
}
