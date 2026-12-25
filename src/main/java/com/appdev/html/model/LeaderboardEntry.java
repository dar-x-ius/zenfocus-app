package com.appdev.html.model;

public class LeaderboardEntry {
    private String username;
    private Long completedTasks;

    public LeaderboardEntry(String username, Long completedTasks) {
        this.username = username;
        this.completedTasks = completedTasks;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(Long completedTasks) {
        this.completedTasks = completedTasks;
    }
}
