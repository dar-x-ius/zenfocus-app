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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.ArrayList;
//Ensure these imports match the locations shown in your sidebar
import com.appdev.html.model.Task;
import com.appdev.html.service.TaskService;

import com.appdev.html.service.UserService;

import jakarta.servlet.http.HttpSession;

import com.appdev.html.model.User;

@Controller
@RequestMapping("/user")
public class DashboardController {

	@Autowired
	private TaskService taskService;

	// Dash board Stuff:
	@GetMapping("/dashboard")
	public String showDashboard(HttpSession session, Model model) {
		// 1. Retrieve the user from the session
		User currentUser = (User) session.getAttribute("loggedInUser");

		// 2. Guard Clause: Redirect to login if no user is found in session
		if (currentUser == null) {
			return "redirect:/user/login";
		}

		// 3. Fetch tasks specifically for this user's ID
		// Inside showDashboard method
		List<Task> userTasks = taskService.getActiveTasksByUserId(currentUser.getId());

		// 4. Populate the model for Thymeleaf
		model.addAttribute("tasks", userTasks != null ? userTasks : new ArrayList<Task>());

		long completed = (userTasks != null) ? userTasks.stream().filter(Task::isCompleted).count() : 0;
		model.addAttribute("completedCount", completed);
		model.addAttribute("userName", currentUser.getFirstname());

		return "dashBoardForm";
	}

}
