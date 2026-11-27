# بقولك ايه · Ba'ollak Eh

Microblogging web application (inspired by Twitter) — Java 17, Spring Boot 3, Thymeleaf, MySQL.

## Requirements

| Tool | Version |
|---|---|
| JDK | 17 or newer |
| MySQL Server | 8.x |
| IntelliJ IDEA | Community or Ultimate (Maven is built in) |

## Run

1. Install MySQL 8 and remember the `root` password.
2. Open `src/main/resources/application.properties` and set:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=YOUR_PASSWORD
   ```
3. Open the `baqollak-java` folder in IntelliJ (**File → Open**) and wait until Maven finishes downloading the libraries.
4. Run `BaqollakApplication.java`.
5. Open http://localhost:8080

The `baqollak` database and all tables are created automatically on the first run.
To create them manually instead, run `database/schema.sql` in MySQL Workbench.

### Demo accounts

On the first run the app fills the database with demo users and posts (`app.seed-demo-data=true`).

| Username | Password |
|---|---|
| `nour_draws` | `123456` |
| `kareem_dev` | `123456` |
| `salma_eats` | `123456` |
| `hamada_fc` | `123456` |
| `mariam_reads` | `123456` |

## Features

- Sign up / log in / log out (passwords hashed with BCrypt)
- Posts up to 280 characters with image, poll, `#hashtags`, `@mentions`, links
- Public or followers-only posts
- Like, repost, quote, reply, bookmark, share — with counters
- Post page with separate counts for reposts, quotes, likes and replies
- Follow / unfollow, followers & following lists
- Mute, block, remove a follower
- Guests can read public posts only
- "For you" and "Following" timelines, trends, search, notifications, pinned posts, light/dark theme

## Project structure

```
src/main/java/com/baqollak/
├── BaqollakApplication.java
├── models/            JPA entities (one class per table)
│   ├── BaseEntity          id + createdAt, parent of every entity
│   ├── User, Post, Poll, PollOption, PollVote, Notification
│   ├── PostInteraction     parent of PostLike, Repost, Bookmark
│   ├── UserRelation        parent of Follow, Block, Mute
│   └── enums/              Audience, NotificationType
├── repositories/      Spring Data JPA repositories
├── services/          Service interfaces
│   └── impl/          Service implementations
├── controllers/       Web controllers (BaseController is the parent)
├── dto/               Forms and view models
├── security/          Login + current user
├── config/            Security, web config, demo data
├── exceptions/        Custom exceptions
└── utils/             Text formatting (links, hashtags, dates)

src/main/resources/
├── application.properties
├── templates/
│   ├── pages/         login, signup, home, post, compose, explore,
│   │                  profile, follow-list, notifications, bookmarks, settings
│   ├── fragments/     layout, post-card, user-row, composer, avatar, icons
│   └── error.html
└── static/
    ├── css/style.css
    ├── js/app.js
    └── images/logo.svg

database/schema.sql    MySQL tables
```

## OOP

| Concept | Where |
|---|---|
| Encapsulation | Private fields with getters/setters; the password hash never leaves `User` |
| Inheritance | `BaseEntity` → all entities · `PostInteraction` → `PostLike`, `Repost`, `Bookmark` · `UserRelation` → `Follow`, `Block`, `Mute` · `BaseController` → all controllers |
| Polymorphism | `NotificationType` — each type overrides `message()` · generic repositories `PostInteractionRepository<T>` and `UserRelationRepository<T>` |
| Abstraction | Every service is an interface (`PostService`) with an implementation (`PostServiceImpl`) |
| Composition | `Post` has a `Poll`, `Poll` has a list of `PollOption` |
