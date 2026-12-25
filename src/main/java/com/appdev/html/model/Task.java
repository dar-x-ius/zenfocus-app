package com.appdev.html.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tasks")
public class Task {

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;
	private boolean isCompleted;
	private boolean isCleared = false;
	private boolean isAbandoned = false;
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Task() {
	}

	public Task(String title, boolean isCompleted) {
		this.title = title;
		this.isCompleted = isCompleted;
		this.isCleared = false; // determines if visible on dash board
		this.isAbandoned = false;
		this.createdAt = LocalDateTime.now(); // Set time stamp on creation
	}

	public boolean isAbandoned() {
		return isAbandoned;
	}

	public void setAbandoned(boolean abandoned) {
		isAbandoned = abandoned;
	}

	// Add this to ensure the date is set even if you don't use the constructor
	@PrePersist
	protected void onCreate() {
		if (this.createdAt == null) {
			this.createdAt = LocalDateTime.now();
		}
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	// Getters and Setters for user, id, title, isCompleted remain the same...

	public boolean isCleared() {
		return isCleared;
	}

	public void setCleared(boolean cleared) {
		isCleared = cleared;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public boolean isCompleted() {
		return isCompleted;
	}

	public void setCompleted(boolean isCompleted) {
		this.isCompleted = isCompleted;
	}
}