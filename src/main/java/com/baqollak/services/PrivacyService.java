package com.baqollak.services;

import com.baqollak.models.Post;
import com.baqollak.models.User;

public interface PrivacyService {

    boolean canView(Post post, User viewer);

    boolean isHiddenFromFeed(User author, User viewer);

    String whyHidden(Post post, User viewer);
}
