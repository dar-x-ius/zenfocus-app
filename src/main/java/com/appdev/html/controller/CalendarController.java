package com.appdev.html.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.format.DateTimeFormatter;
import java.util.Collections;

import com.appdev.html.model.HistoryLog;
import com.appdev.html.model.User;
import com.appdev.html.service.HistoryService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class CalendarController {

	@Autowired
	private HistoryService historyService;

	/** Redirect /user/calendar to the current year and month. */
	@GetMapping("/calendar")
	public String redirectToCurrentMonth() {
		LocalDate today = LocalDate.now();
		return "redirect:/user/calendar/" + today.getYear() + "/" + today.getMonthValue();
	}

	/**
	 * Renders the monthly calendar grid for the given year/month.
	 * Organises HistoryLog entries by day-of-month so each day cell can
	 * display which tasks were CREATED, COMPLETED, or ABANDONED on that day.
	 */
	@GetMapping("/calendar/{year}/{month}")
	public String showCalendar(
			@PathVariable int year,
			@PathVariable int month,
			HttpSession session,
			Model model) {

		User currentUser = (User) session.getAttribute("loggedInUser");
		if (currentUser == null) {
			return "redirect:/user/login";
		}

		// Clamp month to 1–12
		month = Math.max(1, Math.min(12, month));
		YearMonth ym = YearMonth.of(year, month);

		LocalDateTime start = ym.atDay(1).atStartOfDay();
		LocalDateTime end   = ym.atEndOfMonth().atTime(23, 59, 59);

		// Fetch all history logs for the month
		List<HistoryLog> logs = historyService.getUserHistoryBetween(
				currentUser.getId(), start, end);

		// Group logs by day-of-month (1-indexed)
		Map<Integer, List<HistoryLog>> dayMap = new LinkedHashMap<>();
		for (int d = 1; d <= ym.lengthOfMonth(); d++) {
			dayMap.put(d, new ArrayList<>());
		}
		for (HistoryLog log : logs) {
			int day = log.getTimestamp().getDayOfMonth();
			dayMap.get(day).add(log);
		}

		// Day-of-week (0=Sun … 6=Sat) for the first of the month
		int startDayOfWeek = ym.atDay(1).getDayOfWeek().getValue() % 7; // ISO: Mon=1, so %7 makes Sun=0

		// Prev / next month navigation
		YearMonth prev = ym.minusMonths(1);
		YearMonth next = ym.plusMonths(1);

		model.addAttribute("year",           year);
		model.addAttribute("month",          month);
		model.addAttribute("monthName",      ym.getMonth().getDisplayName(
				java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH));
		model.addAttribute("daysInMonth",    ym.lengthOfMonth());
		model.addAttribute("startDayOfWeek", startDayOfWeek);
		model.addAttribute("dayMap",         dayMap);
		model.addAttribute("prevYear",       prev.getYear());
		model.addAttribute("prevMonth",      prev.getMonthValue());
		model.addAttribute("nextYear",       next.getYear());
		model.addAttribute("nextMonth",      next.getMonthValue());
		model.addAttribute("today",          LocalDate.now());
		model.addAttribute("userName",       currentUser.getFirstname());

		return "calendarForm";
	}

	/**
	 * REST endpoint – returns a JSON array of task-activity entries for one
	 * specific calendar day. Called via fetch() by the day-detail modal.
	 *
	 * Response shape: [ { action, taskTitle, time }, … ]
	 */
	@GetMapping("/calendar/day-detail")
	@ResponseBody
	public List<Map<String, String>> getDayDetail(
			@RequestParam int year,
			@RequestParam int month,
			@RequestParam int day,
			HttpSession session) {

		User currentUser = (User) session.getAttribute("loggedInUser");
		if (currentUser == null) {
			return Collections.emptyList();
		}

		LocalDate date  = LocalDate.of(year, month, day);
		LocalDateTime start = date.atStartOfDay();
		LocalDateTime end   = date.atTime(23, 59, 59);

		List<HistoryLog> logs = historyService.getUserHistoryBetween(
				currentUser.getId(), start, end);

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("h:mm a");

		List<Map<String, String>> result = new ArrayList<>();
		for (HistoryLog log : logs) {
			Map<String, String> entry = new LinkedHashMap<>();
			entry.put("action",    log.getAction());
			entry.put("taskTitle", log.getTaskTitle());
			entry.put("time",      log.getTimestamp().format(fmt));
			result.add(entry);
		}
		return result;
	}
}
