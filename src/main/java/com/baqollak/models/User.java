package com.baqollak.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    public static final String[] COLORS = {"#FF5B3A", "#7B5CFF", "#D4F53C", "#5CE1E6", "#FF8FC7", "#FFB938"};

    @Column(nullable = false, length = 40)
    private String name;

    @Column(nullable = false, unique = true, length = 15)
    private String username;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(length = 160)
    private String bio = "";

    @Column(length = 40)
    private String location = "";

    @Column(length = 100)
    private String website = "";

    @Column(nullable = false, length = 7)
    private String color = COLORS[1];

    @Column(name = "avatar_path")
    private String avatarPath;

    @Column(nullable = false)
    private boolean verified = false;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pinned_post_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Post pinnedPost;

    protected User() {
    }

    public User(String name, String username, String email, String passwordHash, String color) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.color = color;
    }

    public String getInitial() {
        if (name == null || name.isBlank()) return "?";
        int first = name.trim().codePointAt(0);
        return new String(Character.toChars(first)).toUpperCase();
    }

    public boolean usesDarkText() {
        return !COLORS[0].equals(color) && !COLORS[1].equals(color);
    }

    public boolean isSameAs(User other) {
        return other != null && getId() != null && getId().equals(other.getId());
    }

    public String getWebsiteUrl() {
        if (website == null || website.isBlank()) return null;
        return website.startsWith("http") ? website : "https://" + website;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public Post getPinnedPost() {
        return pinnedPost;
    }

    public void setPinnedPost(Post pinnedPost) {
        this.pinnedPost = pinnedPost;
    }
}
