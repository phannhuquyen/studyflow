package com.example.studyflow.data.model;

public class Message {

    private String messageId;

    private String groupId;

    private String senderId;

    private String senderName;

    private String senderAvatar;

    // text message
    private String content;

    // image/file url
    private String fileUrl;

    // text | image | file
    private String type;

    private long timestamp;

    public Message() {
    }

    public Message(String messageId,
                   String groupId,
                   String senderId,
                   String senderName,
                   String senderAvatar,
                   String content,
                   String fileUrl,
                   String type,
                   long timestamp) {

        this.messageId = messageId;
        this.groupId = groupId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderAvatar = senderAvatar;
        this.content = content;
        this.fileUrl = fileUrl;
        this.type = type;
        this.timestamp = timestamp;
    }

    // =========================
    // GETTERS
    // =========================

    public String getMessageId() {
        return messageId;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderAvatar() {
        return senderAvatar;
    }

    public String getContent() {
        return content;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getType() {
        return type;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // =========================
    // SETTERS
    // =========================

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public void setSenderAvatar(String senderAvatar) {
        this.senderAvatar = senderAvatar;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}