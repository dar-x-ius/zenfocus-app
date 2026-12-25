package com.appdev.html.service;

import com.appdev.html.model.Task;
import com.appdev.html.dao.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import com.appdev.html.model.LeaderboardEntry;

@Service
public class TaskService {

	@Autowired
	private TaskRepository taskRepository;

	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

	public Task saveTask(Task task) {
		return taskRepository.save(task);
	}

	public void deleteTask(Long id) {
		taskRepository.deleteById(id);
	}

	// Updated to use the new filtered repository method
	public List<Task> getActiveTasksByUserId(Integer id) {
		return taskRepository.findByUserIdAndIsClearedFalse(id);
	}

	public Task getTaskById(Long id) {
		return taskRepository.findById(id).orElse(null);
	}

	/*
	 * Logic to clear all completed tasks for a specific user.
	 */
	public void clearCompletedTasks(Integer userId) {
		List<Task> tasks = taskRepository.findByUserIdAndIsClearedFalse(userId);
		for (Task task : tasks) {
			if (task.isCompleted()) {
				task.setCleared(true);
				taskRepository.save(task);
			}
		}
	}

	public List<Task> getAllTasksByUserId(Integer userId) {
		// You'll need to define findByUserId in your TaskRepository if not already
		// present
		return taskRepository.findByUserId(userId);
	}

	public List<LeaderboardEntry> getLeaderboard() {
		return taskRepository.getLeaderboard();
	}
}