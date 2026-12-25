package com.appdev.html.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.appdev.html.model.LeaderboardEntry;
import com.appdev.html.model.User;
import com.appdev.html.service.TaskService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class LeaderboardController {

	@Autowired
	private TaskService taskService;

	@GetMapping("/leaderboard")
	public String showLeaderboard(HttpSession session, Model model) {
		// 1. Retrieve the user from the session
		User currentUser = (User) session.getAttribute("loggedInUser");

		// 2. Guard Clause: Redirect to login if no user is found in session
		if (currentUser == null) {
			return "redirect:/user/login";
		}

		// 3. Fetch leaderboard data
		List<LeaderboardEntry> leaderboard = taskService.getLeaderboard();

		// 4. Populate the model
		model.addAttribute("leaderboard", leaderboard);
		model.addAttribute("userName", currentUser.getUsername());

		return "leaderboardForm";
	}
}
