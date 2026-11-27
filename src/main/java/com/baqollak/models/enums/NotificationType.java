package com.baqollak.models.enums;

public enum NotificationType {

    LIKE {
        @Override
        public String message() {
            return "liked your post";
        }
    },
    REPOST {
        @Override
        public String message() {
            return "reposted your post";
        }
    },
    REPLY {
        @Override
        public String message() {
            return "replied to you";
        }
    },
    QUOTE {
        @Override
        public String message() {
            return "quoted your post";
        }
    },
    FOLLOW {
        @Override
        public String message() {
            return "followed you";
        }

        @Override
        public boolean linksToPost() {
            return false;
        }
    },
    MENTION {
        @Override
        public String message() {
            return "mentioned you";
        }
    };

    public abstract String message();

    public boolean linksToPost() {
        return true;
    }

    public String cssClass() {
        return "n-" + name().toLowerCase();
    }
}
