package com.baqollak.config;

import com.baqollak.models.Follow;
import com.baqollak.models.Poll;
import com.baqollak.models.Post;
import com.baqollak.models.PostLike;
import com.baqollak.models.Repost;
import com.baqollak.models.User;
import com.baqollak.models.enums.Audience;
import com.baqollak.repositories.FollowRepository;
import com.baqollak.repositories.PostLikeRepository;
import com.baqollak.repositories.PostRepository;
import com.baqollak.repositories.RepostRepository;
import com.baqollak.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "123456";

    private final boolean enabled;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final PostLikeRepository likeRepository;
    private final RepostRepository repostRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(@Value("${app.seed-demo-data:false}") boolean enabled, UserRepository userRepository,
                      PostRepository postRepository, FollowRepository followRepository,
                      PostLikeRepository likeRepository, RepostRepository repostRepository,
                      PasswordEncoder passwordEncoder) {
        this.enabled = enabled;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.followRepository = followRepository;
        this.likeRepository = likeRepository;
        this.repostRepository = repostRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || userRepository.count() > 0) return;

        User official = user("Baqollak Eh", "baqollak", User.COLORS[1], "The official account 💬 Say what's on your mind in 280 characters.");
        official.setVerified(true);
        User nour = user("Nour", "nour_draws", User.COLORS[0], "I draw strangers on the metro ✏️");
        User kareem = user("Kareem", "kareem_dev", User.COLORS[3], "Developer. Mint tea > JavaScript ☕");
        User salma = user("Salma Eats", "salma_eats", User.COLORS[5], "Trying every falafel cart in Alexandria 🥙");
        User hamada = user("Hamada FC", "hamada_fc", User.COLORS[2], "Football analyst at the local café ⚽");
        User mariam = user("Mariam", "mariam_reads", User.COLORS[4], "Books, coffee and Nile sunsets 📚");

        follow(nour, official, kareem, salma, mariam);
        follow(kareem, official, nour, hamada);
        follow(salma, official, nour);
        follow(hamada, official, nour, kareem, salma, mariam);
        follow(mariam, official, nour, salma);

        Post welcome = post(official, 2880, "Welcome to بقولك ايه 👋 Say what's on your mind in 280 characters. Introduce yourself with #first_post", Audience.PUBLIC);
        official.setPinnedPost(welcome);
        Post drawing = post(nour, 35, "Drew a guy sleeping on the metro holding his newspaper upside down 😂 #art #cairo_metro", Audience.PUBLIC);
        Post bug = post(kareem, 70, "Why does the code only work on my machine? 🤡 #coding", Audience.PUBLIC);
        Post football = post(hamada, 300, "Tonight's match is going to be fire 🔥 #football", Audience.PUBLIC);
        Post book = post(mariam, 480, "خلصت رواية امبارح الساعة ٣ الفجر ومش عارفة أنام 📚 #books", Audience.PUBLIC);
        post(nour, 720, "Followers only 🤫 I'm preparing a small exhibition downtown next month!", Audience.FOLLOWERS);
        post(kareem, 1500, "Tip of the day: drink water. The bug isn't going anywhere. #tips", Audience.PUBLIC);

        Post pollPost = new Post(salma, "Most important question in Alexandria 🥙 #food", Audience.PUBLIC);
        pollPost.attachPoll(new Poll(pollPost, List.of("Cart foul", "Homemade foul", "Falafel only", "I skip breakfast"), Duration.ofHours(20)));
        pollPost.setCreatedAt(LocalDateTime.now().minusMinutes(190));
        postRepository.save(pollPost);

        Post reply = new Post(nour, "@kareem_dev delete node_modules and cry a little, it'll work 😂", Audience.PUBLIC);
        reply.markAsReplyTo(bug);
        reply.setCreatedAt(LocalDateTime.now().minusMinutes(50));
        postRepository.save(reply);

        Post quote = new Post(hamada, "This is me at work every single day", Audience.PUBLIC);
        quote.markAsQuoteOf(bug);
        quote.setCreatedAt(LocalDateTime.now().minusMinutes(60));
        postRepository.save(quote);

        Post quote2 = new Post(mariam, "Finally a place to talk in our own words 💜 #first_post", Audience.PUBLIC);
        quote2.markAsQuoteOf(welcome);
        quote2.setCreatedAt(LocalDateTime.now().minusMinutes(2700));
        postRepository.save(quote2);

        like(welcome, nour, kareem, salma, hamada, mariam);
        like(drawing, salma, mariam, kareem, hamada);
        like(bug, nour, hamada);
        like(football, kareem);
        like(book, nour, salma);
        like(reply, kareem, hamada);

        repostRepository.save(new Repost(mariam, drawing));
        repostRepository.save(new Repost(official, drawing));
        repostRepository.save(new Repost(hamada, bug));
    }

    private User user(String name, String username, String color, String bio) {
        User user = new User(name, username, username + "@demo.baqollak", passwordEncoder.encode(DEMO_PASSWORD), color);
        user.setBio(bio);
        user.setLocation("Egypt");
        return userRepository.save(user);
    }

    private void follow(User follower, User... targets) {
        for (User target : targets) {
            followRepository.save(new Follow(follower, target));
        }
    }

    private Post post(User author, long minutesAgo, String text, Audience audience) {
        Post post = new Post(author, text, audience);
        post.setCreatedAt(LocalDateTime.now().minusMinutes(minutesAgo));
        return postRepository.save(post);
    }

    private void like(Post post, User... users) {
        for (User user : users) {
            likeRepository.save(new PostLike(user, post));
        }
    }
}
