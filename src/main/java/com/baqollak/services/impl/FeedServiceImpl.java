package com.baqollak.services.impl;

import com.baqollak.dto.PollOptionView;
import com.baqollak.dto.PollView;
import com.baqollak.dto.PostView;
import com.baqollak.dto.TimelineItem;
import com.baqollak.dto.Trend;
import com.baqollak.models.Poll;
import com.baqollak.models.PollOption;
import com.baqollak.models.PollVote;
import com.baqollak.models.Post;
import com.baqollak.models.PostInteraction;
import com.baqollak.models.Repost;
import com.baqollak.models.User;
import com.baqollak.repositories.BookmarkRepository;
import com.baqollak.repositories.PollVoteRepository;
import com.baqollak.repositories.PostLikeRepository;
import com.baqollak.repositories.PostRepository;
import com.baqollak.repositories.RepostRepository;
import com.baqollak.services.FeedService;
import com.baqollak.services.PrivacyService;
import com.baqollak.services.RelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class FeedServiceImpl implements FeedService {

    private static final int TIMELINE_SIZE = 100;
    private static final Pattern HASHTAG = Pattern.compile("#([\\p{L}\\p{N}_]+)");

    private final PostRepository postRepository;
    private final RepostRepository repostRepository;
    private final PostLikeRepository likeRepository;
    private final BookmarkRepository bookmarkRepository;
    private final PollVoteRepository voteRepository;
    private final PrivacyService privacyService;
    private final RelationService relationService;

    public FeedServiceImpl(PostRepository postRepository, RepostRepository repostRepository,
                           PostLikeRepository likeRepository, BookmarkRepository bookmarkRepository,
                           PollVoteRepository voteRepository, PrivacyService privacyService,
                           RelationService relationService) {
        this.postRepository = postRepository;
        this.repostRepository = repostRepository;
        this.likeRepository = likeRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.voteRepository = voteRepository;
        this.privacyService = privacyService;
        this.relationService = relationService;
    }

    private record Candidate(Post post, User repostedBy, LocalDateTime at) {
    }

    @Override
    public List<TimelineItem> homeTimeline(User viewer, boolean followingOnly) {
        Set<Long> circle = new HashSet<>();
        if (viewer != null) {
            circle.add(viewer.getId());
            relationService.followingOf(viewer).forEach(u -> circle.add(u.getId()));
        }
        List<Candidate> candidates = new ArrayList<>();
        for (Post post : postRepository.findTop200ByReplyFalseOrderByCreatedAtDesc()) {
            if (followingOnly && !circle.contains(post.getAuthor().getId())) continue;
            if (isVisibleInFeed(post, viewer)) {
                candidates.add(new Candidate(post, null, post.getCreatedAt()));
            }
        }
        for (Repost repost : repostRepository.findTop200ByOrderByCreatedAtDesc()) {
            User by = repost.getUser();
            Post post = repost.getPost();
            if (post.isWrittenBy(by)) continue;
            if (followingOnly && !circle.contains(by.getId())) continue;
            if (isVisibleInFeed(post, viewer) && !privacyService.isHiddenFromFeed(by, viewer)) {
                candidates.add(new Candidate(post, by, repost.getCreatedAt()));
            }
        }
        return toTimeline(candidates, viewer);
    }

    @Override
    public List<TimelineItem> profileTimeline(User owner, String tab, User viewer) {
        List<Post> posts;
        switch (tab == null ? "posts" : tab) {
            case "replies" -> posts = postRepository.findByAuthorAndReplyTrueOrderByCreatedAtDesc(owner);
            case "media" -> posts = postRepository.findByAuthorAndImagePathIsNotNullOrderByCreatedAtDesc(owner);
            case "likes" -> posts = likeRepository.findByUserOrderByCreatedAtDesc(owner).stream()
                    .map(PostInteraction::getPost).toList();
            default -> {
                return ownPostsWithReposts(owner, viewer);
            }
        }
        return posts.stream()
                .filter(p -> privacyService.canView(p, viewer))
                .map(p -> TimelineItem.post(view(p, viewer)))
                .toList();
    }

    private List<TimelineItem> ownPostsWithReposts(User owner, User viewer) {
        List<Candidate> candidates = new ArrayList<>();
        for (Post post : postRepository.findByAuthorAndReplyFalseOrderByCreatedAtDesc(owner)) {
            if (privacyService.canView(post, viewer)) {
                candidates.add(new Candidate(post, null, post.getCreatedAt()));
            }
        }
        for (Repost repost : repostRepository.findByUserOrderByCreatedAtDesc(owner)) {
            Post post = repost.getPost();
            if (!post.isWrittenBy(owner) && privacyService.canView(post, viewer)) {
                candidates.add(new Candidate(post, owner, repost.getCreatedAt()));
            }
        }
        List<TimelineItem> items = new ArrayList<>(toTimeline(candidates, viewer));
        Post pinned = owner.getPinnedPost();
        if (pinned != null && privacyService.canView(pinned, viewer)) {
            items.removeIf(item -> item.getView().getPost().getId().equals(pinned.getId()));
            items.add(0, TimelineItem.pinned(view(pinned, viewer)));
        }
        return items;
    }

    private List<TimelineItem> toTimeline(List<Candidate> candidates, User viewer) {
        candidates.sort(Comparator.comparing(Candidate::at).reversed());
        Set<Long> seen = new HashSet<>();
        List<TimelineItem> items = new ArrayList<>();
        for (Candidate c : candidates) {
            if (items.size() >= TIMELINE_SIZE) break;
            if (!seen.add(c.post().getId())) continue;
            PostView view = view(c.post(), viewer);
            items.add(c.repostedBy() == null ? TimelineItem.post(view) : TimelineItem.repost(view, c.repostedBy(), c.at()));
        }
        return items;
    }

    private boolean isVisibleInFeed(Post post, User viewer) {
        return privacyService.canView(post, viewer) && !privacyService.isHiddenFromFeed(post.getAuthor(), viewer);
    }

    @Override
    public PostView view(Post post, User viewer) {
        return buildView(post, viewer, true);
    }

    private PostView buildView(Post post, User viewer, boolean includeQuote) {
        boolean signedIn = viewer != null;
        Post pinned = post.getAuthor().getPinnedPost();
        PostView quoted = null;
        boolean quoteUnavailable = false;
        if (post.getQuoteOf() != null && includeQuote) {
            if (privacyService.canView(post.getQuoteOf(), viewer)) {
                quoted = buildView(post.getQuoteOf(), viewer, false);
            } else {
                quoteUnavailable = true;
            }
        }
        return new PostView(
                post,
                postRepository.countByReplyTo(post),
                repostRepository.countByPost(post),
                postRepository.countByQuoteOf(post),
                likeRepository.countByPost(post),
                signedIn && likeRepository.existsByUserAndPost(viewer, post),
                signedIn && repostRepository.existsByUserAndPost(viewer, post),
                signedIn && bookmarkRepository.existsByUserAndPost(viewer, post),
                post.isWrittenBy(viewer),
                pinned != null && pinned.getId().equals(post.getId()),
                quoted,
                quoteUnavailable,
                pollView(post, viewer)
        );
    }

    private PollView pollView(Post post, User viewer) {
        Poll poll = post.getPoll();
        if (poll == null) return null;
        Long myOptionId = viewer == null ? null : voteRepository.findByUserAndPoll(viewer, poll)
                .map(PollVote::getOption).map(PollOption::getId).orElse(null);
        long total = voteRepository.countByPoll(poll);
        List<PollOptionView> options = new ArrayList<>();
        for (PollOption option : poll.getOptions()) {
            long votes = voteRepository.countByOption(option);
            int percent = total == 0 ? 0 : (int) Math.round(votes * 100.0 / total);
            options.add(new PollOptionView(option.getId(), option.getText(), votes, percent, option.getId().equals(myOptionId)));
        }
        boolean showResults = !poll.isOpen() || myOptionId != null || viewer == null || post.isWrittenBy(viewer);
        return new PollView(post.getId(), options, total, showResults, poll.isOpen(), poll.getTimeLeft());
    }

    @Override
    public List<PostView> thread(Post post, User viewer) {
        LinkedList<PostView> chain = new LinkedList<>();
        Post current = post.getReplyTo();
        while (current != null && chain.size() < 10) {
            if (privacyService.canView(current, viewer)) {
                chain.addFirst(view(current, viewer));
            }
            current = current.getReplyTo();
        }
        return chain;
    }

    @Override
    public List<PostView> replies(Post post, User viewer) {
        return postRepository.findByReplyToOrderByCreatedAtAsc(post).stream()
                .filter(p -> isVisibleInFeed(p, viewer))
                .map(p -> view(p, viewer))
                .toList();
    }

    @Override
    public List<PostView> quotes(Post post, User viewer) {
        return postRepository.findByQuoteOfOrderByCreatedAtDesc(post).stream()
                .filter(p -> isVisibleInFeed(p, viewer))
                .map(p -> view(p, viewer))
                .toList();
    }

    @Override
    public List<PostView> bookmarks(User user) {
        return bookmarkRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(PostInteraction::getPost)
                .filter(p -> privacyService.canView(p, user))
                .map(p -> view(p, user))
                .toList();
    }

    @Override
    public List<PostView> search(String query, User viewer) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) return List.of();
        return postRepository.findByTextContainingIgnoreCaseOrderByCreatedAtDesc(q).stream()
                .filter(p -> isVisibleInFeed(p, viewer))
                .limit(TIMELINE_SIZE)
                .map(p -> view(p, viewer))
                .toList();
    }

    @Override
    public List<Trend> trends(User viewer, int limit) {
        Map<String, Long> counts = new HashMap<>();
        for (Post post : postRepository.findByCreatedAtAfter(LocalDateTime.now().minusDays(7))) {
            if (!privacyService.canView(post, viewer)) continue;
            Matcher matcher = HASHTAG.matcher(post.getText());
            while (matcher.find()) {
                counts.merge(matcher.group(1), 1L, Long::sum);
            }
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(e -> new Trend(e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public long postCount(User owner) {
        return postRepository.countByAuthorAndReplyFalse(owner);
    }
}
