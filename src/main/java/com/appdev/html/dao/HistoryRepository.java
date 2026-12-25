package com.appdev.html.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.appdev.html.model.HistoryLog;

@Repository
public interface HistoryRepository extends JpaRepository<HistoryLog, Long> {

	// Custom query to find history by user ID and sort by newest first
	List<HistoryLog> findByUserIdOrderByTimestampDesc(Integer userId);

	// Fetch history logs for a user within a date/time window, ordered ascending
	List<HistoryLog> findByUserIdAndTimestampBetweenOrderByTimestampAsc(
			Integer userId, LocalDateTime start, LocalDateTime end);
}