package ru.secretfriend.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String username;
    private String secretFriend;
    private String secretAdmirer;
    private List<String> hints;
    private List<Message> inbox;
    private boolean hasGuessed;

    public User(String username) {
        this.username = username;
        this.hints = new ArrayList<>();
        this.inbox = new ArrayList<>();
        this.hasGuessed = false;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getSecretFriend() { return secretFriend; }
    public void setSecretFriend(String secretFriend) { this.secretFriend = secretFriend; }
    public String getSecretAdmirer() { return secretAdmirer; }
    public void setSecretAdmirer(String secretAdmirer) { this.secretAdmirer = secretAdmirer; }
    public List<String> getHints() { return hints; }
    public void addHint(String hint) { hints.add(hint); }
    public List<Message> getInbox() { return inbox; }
    public void addMessage(Message msg) { inbox.add(msg); }
    public boolean isHasGuessed() { return hasGuessed; }
    public void setHasGuessed(boolean hasGuessed) { this.hasGuessed = hasGuessed; }
}