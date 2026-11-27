package com.baqollak.dto;

import com.baqollak.models.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProfileForm {

    @NotBlank(message = "Name can't be empty")
    @Size(max = 40, message = "Name is too long")
    private String name;

    @Size(max = 160, message = "Bio can be up to 160 characters")
    private String bio;

    @Size(max = 40, message = "Location is too long")
    private String location;

    @Size(max = 100, message = "Website is too long")
    private String website;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Pick one of the colors")
    private String color;

    private boolean removeAvatar;

    public static ProfileForm from(User user) {
        ProfileForm form = new ProfileForm();
        form.name = user.getName();
        form.bio = user.getBio();
        form.location = user.getLocation();
        form.website = user.getWebsite();
        form.color = user.getColor();
        return form;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public boolean isRemoveAvatar() {
        return removeAvatar;
    }

    public void setRemoveAvatar(boolean removeAvatar) {
        this.removeAvatar = removeAvatar;
    }
}
