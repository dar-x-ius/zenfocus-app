package com.appdev.html.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
//Ensure these imports match the locations shown in your side bar
import com.appdev.html.model.Task;
import com.appdev.html.service.HistoryService;
import com.appdev.html.service.TaskService;

import com.appdev.html.service.UserService;

import jakarta.servlet.http.HttpSession;

import com.appdev.html.model.User;

@Controller
@RequestMapping("/user")
public class TaskController {

	@Autowired
	private TaskService taskService;

	@Autowired
	private HistoryService historyService; // Inject the new service

	// Helper method to handle smart redirection
	private String getSmartRedirect(String referer) {
		if (referer != null && !referer.isEmpty()) {
			return "redirect:" + referer;
		}
		return "redirect:/user/dashboard";
	}

	@PostMapping("/tasks/add")
	public String addTask(@RequestParam("title") String title, HttpSession session,
			@RequestHeader(value = "Referer", required = false) String referer) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		if (currentUser != null) {
			Task newTask = new Task(title, false);
			newTask.setUser(currentUser);
			taskService.saveTask(newTask);
			historyService.logAction("CREATED", title, currentUser);
		}
		return getSmartRedirect(referer);
	}

	@PostMapping("/tasks/abandon/{id}")
	public String abandonTask(@PathVariable("id") Long id, HttpSession session,
			@RequestHeader(value = "Referer", required = false) String referer) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		Task task = taskService.getTaskById(id);

		if (currentUser != null && task != null && task.getUser().getId().equals(currentUser.getId())) {
			boolean nowAbandoned = !task.isAbandoned();
			task.setAbandoned(nowAbandoned);
			if (nowAbandoned) {
				task.setCompleted(false);
				task.setCleared(true);
			} else {
				task.setCleared(false);
			}
			taskService.saveTask(task);
			
			String action = nowAbandoned ? "ABANDONED" : "REOPENED";
			historyService.logAction(action, task.getTitle(), currentUser);
		}
		return getSmartRedirect(referer);
	}

	@PostMapping("/tasks/delete/{id}")
	public String deleteTask(@PathVariable("id") Long id, HttpSession session,
			@RequestHeader(value = "Referer", required = false) String referer) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		Task task = taskService.getTaskById(id);

		if (currentUser != null && task != null && task.getUser().getId().equals(currentUser.getId())) {
			historyService.logAction("DELETED", task.getTitle(), currentUser);
			taskService.deleteTask(id);
		}
		return getSmartRedirect(referer);
	}

	@PostMapping("/tasks/toggle/{id}")
	public String toggleTask(@PathVariable("id") Long id, HttpSession session,
			@RequestHeader(value = "Referer", required = false) String referer) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		Task task = taskService.getTaskById(id);

		if (currentUser != null && task != null && task.getUser().getId().equals(currentUser.getId())) {
			boolean nowCompleted = !task.isCompleted();
			task.setCompleted(nowCompleted);
			if (nowCompleted) {
				task.setAbandoned(false);
			}
			taskService.saveTask(task);

			String action = nowCompleted ? "COMPLETED" : "REOPENED";
			historyService.logAction(action, task.getTitle(), currentUser);
		}
		return getSmartRedirect(referer);
	}

	@PostMapping("/tasks/clear")
	public String clearCompleted(HttpSession session,
			@RequestHeader(value = "Referer", required = false) String referer) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		if (currentUser != null) {
			taskService.clearCompletedTasks(currentUser.getId());
			historyService.logAction("CLEARED COMPLETED", "Bulk hidden completed tasks", currentUser);
		}
		return getSmartRedirect(referer);
	}

	public HistoryService getHistoryService() {
		return historyService;
	}

	public void setHistoryService(HistoryService historyService) {
		this.historyService = historyService;
	}

	/**
	 * REST endpoint — returns daily activity counts for the last 365 days as JSON.
	 * Used by the contribution heatmap on tasksForm.html.
	 */
	@GetMapping("/tasks/heatmap-data")
	@ResponseBody
	public Map<String, Integer> getHeatmapData(HttpSession session) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		if (currentUser == null) {
			return java.util.Collections.emptyMap();
		}
		LocalDateTime end = LocalDateTime.now();
		LocalDateTime start = end.minusDays(364);
		return historyService.getDailyActivityCounts(currentUser.getId(), start, end);
	}

	@GetMapping("/tasks")
	public String redirectToAll() {
		return "redirect:/user/tasks/all";
	}

	@GetMapping("/tasks/{filter}")
	public String showTaskHistory(@PathVariable("filter") String filter,
			HttpSession session, Model model) {
		User currentUser = (User) session.getAttribute("loggedInUser");
		if (currentUser == null) {
			return "redirect:/user/login";
		}

		// Fetch all tasks for the user, then apply filter
		List<Task> allTasks = taskService.getAllTasksByUserId(currentUser.getId());

		// Compute totals from the full list (always reflects overall counts)
		long total = allTasks.size();
		long completed = allTasks.stream().filter(Task::isCompleted).count();
		long abandoned = allTasks.stream().filter(Task::isAbandoned).count();

		double completedPct = total > 0 ? (double) completed / total * 100 : 0;
		double abandonedPct = total > 0 ? (double) abandoned / total * 100 : 0;

		// Apply filter to the displayed task list
		List<Task> filteredTasks;
		switch (filter) {
			case "completed" -> filteredTasks = allTasks.stream().filter(Task::isCompleted).collect(java.util.stream.Collectors.toList());
			case "abandoned" -> filteredTasks = allTasks.stream().filter(Task::isAbandoned).collect(java.util.stream.Collectors.toList());
			default -> {
				filter = "all";
				filteredTasks = allTasks;
			}
		}

		model.addAttribute("allTasks", filteredTasks);
		model.addAttribute("activeFilter", filter);
		model.addAttribute("totalTasks", total);
		model.addAttribute("completedCount", completed);
		model.addAttribute("completedPercent", String.format("%.1f", completedPct));
		model.addAttribute("abandonedCount", abandoned);
		model.addAttribute("abandonedPercent", String.format("%.1f", abandonedPct));
		model.addAttribute("userName", currentUser.getFirstname());

		return "tasksForm";
	}

}
