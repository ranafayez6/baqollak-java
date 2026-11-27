package com.baqollak.services.impl;

import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.exceptions.NotFoundException;
import com.baqollak.models.Bookmark;
import com.baqollak.models.Poll;
import com.baqollak.models.PollOption;
import com.baqollak.models.PollVote;
import com.baqollak.models.Post;
import com.baqollak.models.PostInteraction;
import com.baqollak.models.PostLike;
import com.baqollak.models.Repost;
import com.baqollak.models.User;
import com.baqollak.models.enums.NotificationType;
import com.baqollak.repositories.BookmarkRepository;
import com.baqollak.repositories.PollOptionRepository;
import com.baqollak.repositories.PollVoteRepository;
import com.baqollak.repositories.PostLikeRepository;
import com.baqollak.repositories.RepostRepository;
import com.baqollak.services.InteractionService;
import com.baqollak.services.NotificationService;
import com.baqollak.services.PostService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InteractionServiceImpl implements InteractionService {

    private final PostService postService;
    private final PostLikeRepository likeRepository;
    private final RepostRepository repostRepository;
    private final BookmarkRepository bookmarkRepository;
    private final PollVoteRepository voteRepository;
    private final PollOptionRepository optionRepository;
    private final NotificationService notificationService;

    public InteractionServiceImpl(PostService postService, PostLikeRepository likeRepository,
                                  RepostRepository repostRepository, BookmarkRepository bookmarkRepository,
                                  PollVoteRepository voteRepository, PollOptionRepository optionRepository,
                                  NotificationService notificationService) {
        this.postService = postService;
        this.likeRepository = likeRepository;
        this.repostRepository = repostRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.voteRepository = voteRepository;
        this.optionRepository = optionRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> likersOf(Post post) {
        return likeRepository.findByPostOrderByCreatedAtDesc(post).stream().map(PostInteraction::getUser).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> repostersOf(Post post) {
        return repostRepository.findByPostOrderByCreatedAtDesc(post).stream().map(PostInteraction::getUser).toList();
    }

    @Override
    public boolean toggleLike(User user, Long postId) {
        Post post = postService.getVisible(postId, user);
        Optional<PostLike> existing = likeRepository.findByUserAndPost(user, post);
        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            return false;
        }
        likeRepository.save(new PostLike(user, post));
        notificationService.notify(post.getAuthor(), user, NotificationType.LIKE, post);
        return true;
    }

    @Override
    public boolean toggleRepost(User user, Long postId) {
        Post post = postService.getVisible(postId, user);
        if (post.isFollowersOnly()) {
            throw new ActionNotAllowedException("Followers-only posts can't be reposted.");
        }
        Optional<Repost> existing = repostRepository.findByUserAndPost(user, post);
        if (existing.isPresent()) {
            repostRepository.delete(existing.get());
            return false;
        }
        repostRepository.save(new Repost(user, post));
        notificationService.notify(post.getAuthor(), user, NotificationType.REPOST, post);
        return true;
    }

    @Override
    public boolean toggleBookmark(User user, Long postId) {
        Post post = postService.getVisible(postId, user);
        Optional<Bookmark> existing = bookmarkRepository.findByUserAndPost(user, post);
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            return false;
        }
        bookmarkRepository.save(new Bookmark(user, post));
        return true;
    }

    @Override
    public void vote(User user, Long postId, Long optionId) {
        Post post = postService.getVisible(postId, user);
        Poll poll = post.getPoll();
        if (poll == null) {
            throw new NotFoundException("This post has no poll.");
        }
        if (!poll.isOpen()) {
            throw new ActionNotAllowedException("This poll has ended.");
        }
        if (voteRepository.existsByUserAndPoll(user, poll)) {
            throw new ActionNotAllowedException("You already voted.");
        }
        PollOption option = optionRepository.findById(optionId)
                .filter(o -> o.getPoll().getId().equals(poll.getId()))
                .orElseThrow(() -> new NotFoundException("That choice doesn't exist."));
        voteRepository.save(new PollVote(user, option));
    }
}
