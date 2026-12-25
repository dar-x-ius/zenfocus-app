package com.appdev.html.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import com.appdev.html.model.Task;
import com.appdev.html.model.LeaderboardEntry;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

	// Updated to only find tasks that haven't been cleared from the dashboard
	List<Task> findByUserIdAndIsClearedFalse(Integer userId);

	List<Task> findByUserId(Integer userId);

	@Query("SELECT new com.appdev.html.model.LeaderboardEntry(u.username, SUM(CASE WHEN t.isCompleted = true THEN 1L ELSE 0L END)) " +
	       "FROM User u LEFT JOIN Task t ON u = t.user " +
	       "GROUP BY u.id, u.username " +
	       "ORDER BY SUM(CASE WHEN t.isCompleted = true THEN 1L ELSE 0L END) DESC")
	List<LeaderboardEntry> getLeaderboard();
}