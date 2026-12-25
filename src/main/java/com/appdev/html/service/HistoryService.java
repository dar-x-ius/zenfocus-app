package com.appdev.html.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.appdev.html.dao.HistoryRepository;
import com.appdev.html.model.HistoryLog;
import com.appdev.html.model.User;

@Service
public class HistoryService {

	@Autowired
	private HistoryRepository historyRepository;

	/**
	 * Creates and persists a new log entry for a specific user action.
	 */
	public void logAction(String action, String taskTitle, User user) {
		historyRepository.save(new HistoryLog(action, taskTitle, user));
	}

	/**
	 * Retrieves the full history for a specific user.
	 */
	public List<HistoryLog> getUserHistory(Integer userId) {
		return historyRepository.findByUserIdOrderByTimestampDesc(userId);
	}

	/**
	 * Retrieves history logs for a user within a specific date/time range, ordered ascending.
	 */
	public List<HistoryLog> getUserHistoryBetween(Integer userId, LocalDateTime start, LocalDateTime end) {
		return historyRepository.findByUserIdAndTimestampBetweenOrderByTimestampAsc(userId, start, end);
	}

	/**
	 * Returns a map of date-string (yyyy-MM-dd) to activity count for the heatmap.
	 * Only counts meaningful actions: CREATED, COMPLETED, ABANDONED.
	 */
	public Map<String, Integer> getDailyActivityCounts(Integer userId, LocalDateTime start, LocalDateTime end) {
		List<HistoryLog> logs = getUserHistoryBetween(userId, start, end);
		Map<String, Integer> counts = new LinkedHashMap<>();
		for (HistoryLog log : logs) {
			String key = log.getTimestamp().toLocalDate().toString();
			counts.merge(key, 1, Integer::sum);
		}
		return counts;
	}
}