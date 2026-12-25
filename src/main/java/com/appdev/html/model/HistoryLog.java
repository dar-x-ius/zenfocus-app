package com.appdev.html.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "history_logs")
public class HistoryLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String action; // e.g., "TASK_CREATED", "TASK_COMPLETED"
	private String taskTitle;
	private LocalDateTime timestamp;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	public HistoryLog() {
	}

	public HistoryLog(String action, String taskTitle, User user) {
		this.action = action;
		this.taskTitle = taskTitle;
		this.user = user;
		this.timestamp = LocalDateTime.now();
	}

	// Standard Getters and Setters...
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getTaskTitle() {
		return taskTitle;
	}

	public void setTaskTitle(String taskTitle) {
		this.taskTitle = taskTitle;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}