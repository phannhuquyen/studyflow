package com.example.studyflow.data.model;

public class GroupNotificationModel {

    private String groupId;

    private String userId;

    private boolean enabled;

    public GroupNotificationModel() {
    }

    public GroupNotificationModel(
            String groupId,
            String userId,
            boolean enabled
    ) {
        this.groupId = groupId;
        this.userId = userId;
        this.enabled = enabled;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}