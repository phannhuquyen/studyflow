package com.example.studyflow.data.model;

import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class GroupModel {

    private String groupId;

    private String name;

    private String avatarUrl;

    private String subject;

    private String createdBy;

    private List<String> members;

    private String joinCode;

    private String lastMessage;

    private Timestamp lastMessageTime;

    // ảnh trong nhóm
    private List<String> images;

    // file .doc .pdf ...
    private List<String> files;

    public GroupModel() {

        members = new ArrayList<>();

        images = new ArrayList<>();

        files = new ArrayList<>();
    }

    // =========================
    // GETTERS
    // =========================

    public String getGroupId() {
        return groupId;
    }

    public String getName() {
        return name;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getSubject() {
        return subject;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public List<String> getMembers() {
        return members;
    }

    public int getMemberCount() {

        if (members == null) {
            return 0;
        }

        return members.size();
    }

    public String getJoinCode() {
        return joinCode;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public Timestamp getLastMessageTime() {
        return lastMessageTime;
    }

    public List<String> getImages() {
        return images;
    }

    public List<String> getFiles() {
        return files;
    }

    // =========================
    // SETTERS
    // =========================

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }

    public void setJoinCode(String joinCode) {
        this.joinCode = joinCode;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public void setLastMessageTime(Timestamp lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }
}