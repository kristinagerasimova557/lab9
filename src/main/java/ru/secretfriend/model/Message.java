package ru.secretfriend.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private String from;
    private String to;
    private String content;
    private LocalDateTime timestamp;
    private boolean isRead;

    public Message(String from, String to, String content) {
        this.from = from;
        this.to = to;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }
    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    @Override
    public String toString() {
        String sender = (from == null || from.isEmpty()) ? "Аноним" : from;
        return "[" + timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")) +
                "] " + sender + " → " + to + ": " + content;
    }
}