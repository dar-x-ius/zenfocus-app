package com.appdev.html.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.appdev.html.model.User;
import com.appdev.html.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class ProfileController {

	@Autowired
	private UserService userService;

	@GetMapping("/profile")
	public String showProfile(HttpSession session, Model model) {
		User currentUser = (User) session.getAttribute("loggedInUser");

		if (currentUser == null) {
			return "redirect:/user/login";
		}
		
		model.addAttribute("user", currentUser);
		return "profileForm";
	}

	@PostMapping("/profile/update")
	public String updateProfile(
			@RequestParam("username") String username,
			@RequestParam("profileDescription") String profileDescription,
			HttpSession session, 
			RedirectAttributes redirectAttributes) {
			
		User currentUser = (User) session.getAttribute("loggedInUser");

		if (currentUser == null) {
			return "redirect:/user/login";
		}
		
		// If they changed username, check if it already exists (if it's not their own)
		if (!currentUser.getUsername().equals(username) && userService.existByUsername(username)) {
			redirectAttributes.addFlashAttribute("errorProfile", "Username already exists!");
			return "redirect:/user/profile";
		}

		currentUser.setUsername(username);
		currentUser.setProfileDescription(profileDescription);
		
		userService.updateUser(currentUser);
		
		// Update session object
		session.setAttribute("loggedInUser", currentUser);
		
		redirectAttributes.addFlashAttribute("successProfile", "Profile updated successfully!");
		return "redirect:/user/profile";
	}

	@PostMapping("/profile/change-password")
	public String changePassword(
			@RequestParam("oldPassword") String oldPassword,
			@RequestParam("newPassword") String newPassword,
			@RequestParam("confirmPassword") String confirmPassword,
			HttpSession session, 
			RedirectAttributes redirectAttributes) {
			
		User currentUser = (User) session.getAttribute("loggedInUser");

		if (currentUser == null) {
			return "redirect:/user/login";
		}

		if (!userService.checkPassword(currentUser, oldPassword)) {
			redirectAttributes.addFlashAttribute("errorPassword", "Incorrect old password.");
			return "redirect:/user/profile";
		}
		
		if (!newPassword.equals(confirmPassword)) {
			redirectAttributes.addFlashAttribute("errorPassword", "New passwords do not match.");
			return "redirect:/user/profile";
		}

		userService.updatePassword(currentUser, newPassword);
		
		// Update session object
		session.setAttribute("loggedInUser", currentUser);
		
		redirectAttributes.addFlashAttribute("successPassword", "Password changed successfully!");
		return "redirect:/user/profile";
	}
}
