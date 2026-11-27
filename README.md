<div align="center">

<img src="src/main/resources/static/images/logo.svg" width="110" alt="Baqollak Eh logo">

# بقولك ايه · Ba'ollak Eh

**A microblogging web application inspired by Twitter — say what's on your mind in 280 characters.**

*"Ba'ollak Eh" is Egyptian Arabic for "hey, listen…"*

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)

<img src="docs/screenshots/02-home.png" width="900" alt="Home timeline">

</div>

---

## Table of contents

1. [Overview](#overview)
2. [Screenshots](#screenshots)
3. [Features](#features)
4. [Tech stack](#tech-stack)
5. [Architecture](#architecture)
6. [Project structure](#project-structure)
7. [Object-oriented design](#object-oriented-design)
8. [Database](#database)
9. [Getting started](#getting-started)
10. [Configuration](#configuration)
11. [Routes](#routes)
12. [Security](#security)
13. [Troubleshooting](#troubleshooting)

---

## Overview

**Ba'ollak Eh** is a full-stack microblogging platform. Registered users publish short posts (up to 280 characters), follow each other, and interact through likes, reposts, quote posts and replies. Every interaction has a live counter, and each post has its own page that breaks those counters down.

Posts are public by default, but an author can restrict any post to **followers only**. Users can **mute** accounts they don't want to see, **block** accounts from viewing their posts, and **remove** people from their followers. Visitors without an account can browse public posts in read-only mode.

The application is server-rendered with Spring MVC and Thymeleaf, stores its data in MySQL through Spring Data JPA, and is organised in clean layers: **models → repositories → services → controllers → pages**.

---

## Screenshots

### Sign in
<img src="docs/screenshots/01-login.png" width="900" alt="Login page">

### Post page — counters for reposts, quotes, likes and replies
<img src="docs/screenshots/03-post.png" width="900" alt="Post page">

### Profile — pinned post, followers-only posts and tabs
<img src="docs/screenshots/04-profile.png" width="900" alt="Profile page">

<table>
  <tr>
    <td width="50%"><b>Explore — trends and people</b><br><img src="docs/screenshots/05-explore.png" alt="Explore page"></td>
    <td width="50%"><b>Notifications</b><br><img src="docs/screenshots/06-notifications.png" alt="Notifications page"></td>
  </tr>
  <tr>
    <td width="50%"><b>Composer with a poll</b><br><img src="docs/screenshots/07-compose-poll.png" alt="Composer with poll"></td>
    <td width="50%"><b>Settings — profile, theme, muted and blocked accounts</b><br><img src="docs/screenshots/08-settings.png" alt="Settings page"></td>
  </tr>
</table>

### Dark mode
<img src="docs/screenshots/09-home-dark.png" width="900" alt="Dark mode">

### Mobile
<p>
  <img src="docs/screenshots/10-mobile-home.png" width="260" alt="Mobile home">
  &nbsp;
  <img src="docs/screenshots/11-mobile-profile.png" width="260" alt="Mobile profile">
  &nbsp;
  <img src="docs/screenshots/12-mobile-post.png" width="260" alt="Mobile post page">
</p>

---

## Features

### Core requirements

| Requirement | Implementation |
|---|---|
| Registered users can post | Posts of up to **280 characters**, validated on the server (Unicode-aware) |
| Like | Toggle like; notification sent to the author |
| Repost (retweet) | Toggle repost; reposts appear in followers' timelines with a "reposted" label |
| Quote post | A repost with a comment — the original post is embedded inside the new one |
| Reply | Threaded replies; the post page shows the full parent chain |
| Counters next to buttons | Replies, reposts (+ quotes) and likes on every post in every timeline |
| Counters on the post page | Separate counts for **Reposts**, **Quotes**, **Likes** and **Replies**, each with its own list |
| Unregistered users read public posts only | Guests can browse timelines, posts, profiles and search; every action asks them to sign in |
| Public by default, followers-only option | Audience selector in the composer; followers-only posts are invisible to non-followers and can't be reposted or quoted |
| Follow / followers | Follow and unfollow, followers and following lists on every profile |
| Mute | Hides a user's posts and reposts from your timelines — they are not notified |
| Block | Blocked users can't see your posts or follow you; existing follows are removed both ways |
| Remove a follower | Remove someone from your followers list without blocking them |

### Extra features

- **Timelines** — *For you* (everyone) and *Following* (only people you follow)
- **Hashtags, mentions and links** — clickable `#tags`, `@mentions` and URLs inside posts
- **Trends** — the most used hashtags of the last 7 days
- **Search** — posts and people, with separate result tabs
- **Notifications** — likes, reposts, replies, quotes, follows and mentions, with an unread badge
- **Polls** — 2 to 4 choices, open for 24 hours, one vote per user
- **Images** — attach one image per post (JPG, PNG, GIF or WEBP, up to 5 MB)
- **Bookmarks** — private saved posts
- **Pinned post** — pin one of your posts to the top of your profile
- **Delete post** — replies and quotes of a deleted post stay, marked as "deleted"
- **Profile customisation** — name, bio, location, website, photo and a personal "vibe colour"
- **Light / dark / system theme**
- **Responsive design** — desktop three-column layout, tablet and mobile layouts with a bottom navigation bar

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3 (Spring MVC) |
| Views | Thymeleaf 3 with reusable fragments |
| Persistence | Spring Data JPA · Hibernate 6 |
| Database | MySQL 8 |
| Security | Spring Security 6 · BCrypt password hashing · CSRF protection |
| Validation | Jakarta Bean Validation |
| Front end | HTML5 · CSS3 (custom design system, no framework) · vanilla JavaScript |
| Build | Maven |

---

## Architecture

```mermaid
flowchart LR
    Browser["Browser<br/>(HTML · CSS · JS)"] -->|HTTP| Controllers
    subgraph Spring Boot application
        Controllers["Controllers<br/>(Spring MVC)"] --> Services["Services<br/>(business rules)"]
        Services --> Repositories["Repositories<br/>(Spring Data JPA)"]
        Controllers --> Views["Thymeleaf pages<br/>& fragments"]
        Security["Spring Security"] -.-> Controllers
    end
    Repositories --> DB[("MySQL")]
```

- **Controllers** receive requests, call services and choose the page to render.
- **Services** hold all the business rules — who can see a post, who can follow whom, how timelines are built.
- **Repositories** are the only layer that talks to the database.
- **Pages** never touch the database; they only display the view models prepared by the services.

---

## Project structure

```
baqollak-java/
├── pom.xml
├── database/
│   └── schema.sql                      MySQL schema (tables, keys, constraints)
├── docs/screenshots/                   Images used in this README
└── src/main/
    ├── java/com/baqollak/
    │   ├── BaqollakApplication.java    Entry point
    │   ├── models/                     JPA entities — one class per table
    │   │   ├── BaseEntity.java
    │   │   ├── User.java
    │   │   ├── Post.java
    │   │   ├── Poll.java · PollOption.java · PollVote.java
    │   │   ├── PostInteraction.java    → PostLike, Repost, Bookmark
    │   │   ├── UserRelation.java       → Follow, Block, Mute
    │   │   ├── Notification.java
    │   │   └── enums/                  Audience, NotificationType
    │   ├── repositories/               Spring Data repositories (incl. generic base repositories)
    │   ├── services/                   Service interfaces
    │   │   └── impl/                   Service implementations
    │   ├── controllers/                Auth, Home, Post, Profile, Explore, Notification, Bookmark, Settings
    │   ├── dto/                        Forms (SignupForm, PostForm, ProfileForm) and view models
    │   ├── security/                   User details service, current-user provider
    │   ├── config/                     Security, web and demo-data configuration
    │   ├── exceptions/                 NotFoundException, ActionNotAllowedException
    │   └── utils/                      TextFormatter (links, hashtags, mentions, dates)
    └── resources/
        ├── application.properties
        ├── templates/
        │   ├── pages/                  login · signup · home · post · compose · explore
        │   │                           profile · follow-list · notifications · bookmarks · settings
        │   ├── fragments/              layout · post-card · user-row · composer · avatar · icons
        │   └── error.html
        └── static/
            ├── css/style.css
            ├── js/app.js
            └── images/logo.svg
```

---

## Object-oriented design

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -Long id
        -LocalDateTime createdAt
    }
    class User
    class Post
    class Poll
    class PollOption
    class PollVote
    class Notification
    class PostInteraction {
        <<abstract>>
        -User user
        -Post post
    }
    class UserRelation {
        <<abstract>>
        -User user
        -User target
    }
    BaseEntity <|-- User
    BaseEntity <|-- Post
    BaseEntity <|-- Poll
    BaseEntity <|-- PollOption
    BaseEntity <|-- PollVote
    BaseEntity <|-- Notification
    BaseEntity <|-- PostInteraction
    BaseEntity <|-- UserRelation
    PostInteraction <|-- PostLike
    PostInteraction <|-- Repost
    PostInteraction <|-- Bookmark
    UserRelation <|-- Follow
    UserRelation <|-- Block
    UserRelation <|-- Mute
    Post "1" *-- "0..1" Poll
    Poll "1" *-- "2..4" PollOption
    User "1" --> "*" Post : writes
```

| Principle | Where it is applied |
|---|---|
| **Encapsulation** | All fields are `private` and exposed through getters/setters. The password hash never leaves `User`, and state changes go through intention-revealing methods such as `Post.markAsReplyTo()` and `Notification.markRead()`. |
| **Inheritance** | `BaseEntity` gives every entity an `id` and `createdAt`. `PostInteraction` is the parent of `PostLike`, `Repost` and `Bookmark`; `UserRelation` is the parent of `Follow`, `Block` and `Mute`. All controllers extend `BaseController`. |
| **Polymorphism** | Each `NotificationType` constant overrides `message()`. The generic repositories `PostInteractionRepository<T>` and `UserRelationRepository<T>` serve every subclass through one interface. |
| **Abstraction** | Every service is defined as an interface (`PostService`, `FeedService`, `PrivacyService`…) with a separate implementation in `services/impl`. Controllers depend on the interfaces only. |
| **Composition** | A `Post` owns an optional `Poll`, and a `Poll` owns its list of `PollOption`s (cascade + orphan removal). |

---

## Database

```mermaid
erDiagram
    USERS ||--o{ POSTS : writes
    USERS ||--o| POSTS : pins
    POSTS ||--o{ POSTS : "reply to"
    POSTS ||--o{ POSTS : "quote of"
    POSTS ||--o| POLLS : has
    POLLS ||--|{ POLL_OPTIONS : has
    POLL_OPTIONS ||--o{ POLL_VOTES : receives
    USERS ||--o{ POLL_VOTES : casts
    USERS ||--o{ POST_LIKES : gives
    POSTS ||--o{ POST_LIKES : receives
    USERS ||--o{ REPOSTS : makes
    POSTS ||--o{ REPOSTS : receives
    USERS ||--o{ BOOKMARKS : saves
    POSTS ||--o{ BOOKMARKS : "saved in"
    USERS ||--o{ FOLLOWS : "follows / followed"
    USERS ||--o{ BLOCKS : "blocks / blocked"
    USERS ||--o{ MUTES : "mutes / muted"
    USERS ||--o{ NOTIFICATIONS : receives
```

| Table | Purpose | Key constraints |
|---|---|---|
| `users` | Accounts and profiles | unique `username`, unique `email` |
| `posts` | Posts, replies and quotes | `reply_to_id` / `quote_of_id` → `ON DELETE SET NULL` |
| `polls`, `poll_options`, `poll_votes` | Polls | one vote per user per poll — `UNIQUE (user_id, poll_id)` |
| `post_likes`, `reposts`, `bookmarks` | Interactions | `UNIQUE (user_id, post_id)` — no double likes or reposts |
| `follows`, `blocks`, `mutes` | Relations between users | `UNIQUE (user_id, target_id)` |
| `notifications` | Activity feed | indexed by recipient |

Counters are never stored — they are calculated with `COUNT` queries, so they can't drift out of sync. The full schema is in [`database/schema.sql`](database/schema.sql).

---

## Getting started

### Prerequisites

| Tool | Version | Download |
|---|---|---|
| JDK | 17 or newer | [Eclipse Temurin](https://adoptium.net/) |
| MySQL Server | 8.x | [MySQL Installer](https://dev.mysql.com/downloads/installer/) |
| IDE | IntelliJ IDEA or VS Code | [IntelliJ](https://www.jetbrains.com/idea/download/) · [VS Code](https://code.visualstudio.com/) |

### 1. Install MySQL

1. Run **MySQL Installer**, choose **Custom**, and select **MySQL Server 8.x** and **MySQL Workbench**.
2. On the **Accounts and Roles** step, set the `root` password. The project uses `root` by default.
3. Keep **Start the MySQL Server at System Startup** enabled.

### 2. Get the code

```bash
git clone https://github.com/ranafayez6/baqollak-java.git
cd baqollak-java
```

### 3. Set your MySQL password

If your `root` password is not `root`, edit `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 4. Run

<details open>
<summary><b>IntelliJ IDEA</b></summary>

1. **File → Open** and select the `baqollak-java` folder.
2. Wait for Maven to finish importing.
3. Open `BaqollakApplication.java` and click the green ▶ **Run** button.

</details>

<details>
<summary><b>VS Code</b></summary>

1. Install the **Extension Pack for Java** and **Spring Boot Extension Pack**.
2. **File → Open Folder** and select the `baqollak-java` folder.
3. Wait until the status bar shows **Java: Ready**.
4. Open `BaqollakApplication.java` and click **Run** above the `main` method.

</details>

<details>
<summary><b>Command line (Maven installed)</b></summary>

```bash
mvn spring-boot:run
```

</details>

Then open **http://localhost:8080**.

On the first run the application creates the `baqollak` database and all its tables automatically, and fills them with demo data.

### Demo accounts

All demo accounts use the password **`123456`**.

| Username | Description |
|---|---|
| `nour_draws` | Illustrator — has a followers-only post |
| `kareem_dev` | Developer |
| `salma_eats` | Food lover — has a poll |
| `hamada_fc` | Football fan |
| `mariam_reads` | Book lover |
| `baqollak` | Official verified account |

---

## Configuration

All settings live in `src/main/resources/application.properties`.

| Property | Default | Description |
|---|---|---|
| `server.port` | `8080` | HTTP port |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/baqollak?createDatabaseIfNotExist=true…` | MySQL connection; the database is created if missing |
| `spring.datasource.username` | `root` | MySQL user |
| `spring.datasource.password` | `root` | MySQL password |
| `spring.jpa.hibernate.ddl-auto` | `update` | Creates and updates tables from the entities |
| `spring.servlet.multipart.max-file-size` | `5MB` | Maximum image size |
| `app.upload-dir` | `uploads` | Folder where uploaded images are stored |
| `app.seed-demo-data` | `true` | Fill an empty database with demo users and posts |

---

## Routes

| Method | Path | Description | Access |
|---|---|---|---|
| GET | `/` | Home timeline (`?tab=following`) | Everyone |
| GET / POST | `/login`, `/signup` | Authentication | Everyone |
| POST | `/logout` | Log out | Signed in |
| GET | `/explore?q=` | Trends, people and search | Everyone |
| GET | `/posts/{id}` | Post page with replies | Everyone* |
| GET | `/posts/{id}/{quotes\|reposts\|likes}` | Post page tabs | Everyone* |
| GET | `/compose?replyTo=&quoteOf=` | Write a post, reply or quote | Signed in |
| POST | `/posts` | Create a post | Signed in |
| POST | `/posts/{id}/{like\|repost\|bookmark\|pin\|vote\|delete}` | Post actions | Signed in |
| GET | `/u/{username}` | Profile (`?tab=replies\|media\|likes`) | Everyone* |
| GET | `/u/{username}/{followers\|following}` | Follow lists | Everyone |
| POST | `/u/{username}/{follow\|unfollow\|mute\|unmute\|block\|unblock\|remove-follower}` | Relations | Signed in |
| GET | `/notifications` | Notifications | Signed in |
| GET | `/bookmarks` | Saved posts | Signed in |
| GET / POST | `/settings`, `/settings/profile` | Profile and preferences | Signed in |

\* Followers-only posts and blocked accounts are filtered by `PrivacyService`.

---

## Security

- Passwords are hashed with **BCrypt** — plain passwords are never stored.
- Every form is protected against **CSRF** by Spring Security.
- All write actions require authentication; guests are redirected to sign in.
- Authorisation rules (delete only your own posts, no reposting followers-only posts, block rules, one vote per poll) are enforced in the **service layer**, not only in the UI.
- User text is HTML-escaped before hashtags, mentions and links are turned into links, preventing XSS.
- Uploaded files are restricted to image types, renamed with random UUIDs and size-limited.

---

## Troubleshooting

| Error | Cause | Fix |
|---|---|---|
| `Access denied for user 'root'@'localhost'` | Wrong MySQL password | Update `spring.datasource.password` |
| `Communications link failure` | MySQL isn't running | Start the **MySQL80/MySQL84** service from Windows **Services** |
| `Port 8080 was already in use` | Another instance is running | Stop it, or set `server.port=8081` |
| `release version 17 not supported` | The IDE uses an older JDK | Select JDK 17+ in the project settings |
| Tables look outdated after changing entities | Old schema in MySQL | Drop the `baqollak` database and run again |
