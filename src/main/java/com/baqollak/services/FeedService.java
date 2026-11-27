package com.baqollak.services;

import com.baqollak.dto.PostView;
import com.baqollak.dto.TimelineItem;
import com.baqollak.dto.Trend;
import com.baqollak.models.Post;
import com.baqollak.models.User;

import java.util.List;

public interface FeedService {

    List<TimelineItem> homeTimeline(User viewer, boolean followingOnly);

    List<TimelineItem> profileTimeline(User owner, String tab, User viewer);

    PostView view(Post post, User viewer);

    List<PostView> thread(Post post, User viewer);

    List<PostView> replies(Post post, User viewer);

    List<PostView> quotes(Post post, User viewer);

    List<PostView> bookmarks(User user);

    List<PostView> search(String query, User viewer);

    List<Trend> trends(User viewer, int limit);

    long postCount(User owner);
}
