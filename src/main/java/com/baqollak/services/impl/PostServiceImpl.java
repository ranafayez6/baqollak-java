package com.baqollak.services.impl;

import com.baqollak.dto.PostForm;
import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.exceptions.NotFoundException;
import com.baqollak.models.Poll;
import com.baqollak.models.Post;
import com.baqollak.models.User;
import com.baqollak.models.enums.Audience;
import com.baqollak.models.enums.NotificationType;
import com.baqollak.repositories.PostRepository;
import com.baqollak.repositories.UserRepository;
import com.baqollak.services.FileStorageService;
import com.baqollak.services.NotificationService;
import com.baqollak.services.PostService;
import com.baqollak.services.PrivacyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class PostServiceImpl implements PostService {

    private static final Pattern MENTION = Pattern.compile("@([A-Za-z0-9_]{2,20})");
    private static final Duration POLL_LENGTH = Duration.ofDays(1);

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PrivacyService privacyService;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    public PostServiceImpl(PostRepository postRepository, UserRepository userRepository, PrivacyService privacyService,
                           NotificationService notificationService, FileStorageService fileStorageService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.privacyService = privacyService;
        this.notificationService = notificationService;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public Post create(User author, PostForm form, MultipartFile image) {
        String text = form.getText() == null ? "" : form.getText().trim();
        if (text.codePointCount(0, text.length()) > Post.MAX_LENGTH) {
            throw new ActionNotAllowedException("Posts can be up to " + Post.MAX_LENGTH + " characters.");
        }
        boolean hasImage = image != null && !image.isEmpty();
        List<String> choices = form.isPollEnabled() ? form.getPollChoices() : List.of();
        if (form.isPollEnabled() && choices.size() < Poll.MIN_OPTIONS) {
            throw new ActionNotAllowedException("A poll needs at least " + Poll.MIN_OPTIONS + " choices.");
        }

        Post parent = form.getReplyTo() == null ? null : getVisible(form.getReplyTo(), author);
        Post quoted = form.getQuoteOf() == null ? null : getVisible(form.getQuoteOf(), author);
        if (quoted != null && quoted.isFollowersOnly()) {
            throw new ActionNotAllowedException("Followers-only posts can't be quoted.");
        }
        if (text.isEmpty() && !hasImage && choices.isEmpty() && quoted == null) {
            throw new ActionNotAllowedException("Your post is empty!");
        }

        Audience audience = parent != null || form.getAudience() == null ? Audience.PUBLIC : form.getAudience();
        Post post = new Post(author, text, audience);
        if (parent != null) post.markAsReplyTo(parent);
        if (quoted != null) post.markAsQuoteOf(quoted);
        if (hasImage) {
            post.setImagePath(fileStorageService.storeImage(image));
        } else if (!choices.isEmpty()) {
            post.attachPoll(new Poll(post, choices.subList(0, Math.min(choices.size(), Poll.MAX_OPTIONS)), POLL_LENGTH));
        }
        Post saved = postRepository.save(post);

        Set<Long> notified = new HashSet<>();
        if (parent != null) {
            notificationService.notify(parent.getAuthor(), author, NotificationType.REPLY, saved);
            notified.add(parent.getAuthor().getId());
        }
        if (quoted != null) {
            notificationService.notify(quoted.getAuthor(), author, NotificationType.QUOTE, saved);
            notified.add(quoted.getAuthor().getId());
        }
        notifyMentions(saved, author, notified);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Post getById(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new NotFoundException("This post was deleted or doesn't exist."));
    }

    @Override
    @Transactional(readOnly = true)
    public Post getVisible(Long id, User viewer) {
        Post post = getById(id);
        String reason = privacyService.whyHidden(post, viewer);
        if (reason != null) {
            throw new ActionNotAllowedException(reason);
        }
        return post;
    }

    @Override
    public void delete(User user, Long postId) {
        Post post = getById(postId);
        if (!post.isWrittenBy(user)) {
            throw new ActionNotAllowedException("You can only delete your own posts.");
        }
        User author = userRepository.findById(post.getAuthor().getId()).orElseThrow();
        if (author.getPinnedPost() != null && author.getPinnedPost().getId().equals(post.getId())) {
            author.setPinnedPost(null);
        }
        fileStorageService.delete(post.getImagePath());
        postRepository.delete(post);
    }

    @Override
    public boolean togglePin(User user, Long postId) {
        Post post = getById(postId);
        if (!post.isWrittenBy(user) || post.isReply()) {
            throw new ActionNotAllowedException("You can only pin your own posts.");
        }
        User me = userRepository.findById(user.getId()).orElseThrow();
        boolean alreadyPinned = me.getPinnedPost() != null && me.getPinnedPost().getId().equals(post.getId());
        me.setPinnedPost(alreadyPinned ? null : post);
        return !alreadyPinned;
    }

    private void notifyMentions(Post post, User author, Set<Long> alreadyNotified) {
        Matcher matcher = MENTION.matcher(post.getText());
        while (matcher.find()) {
            userRepository.findByUsernameIgnoreCase(matcher.group(1)).ifPresent(mentioned -> {
                if (alreadyNotified.add(mentioned.getId())) {
                    notificationService.notify(mentioned, author, NotificationType.MENTION, post);
                }
            });
        }
    }
}
