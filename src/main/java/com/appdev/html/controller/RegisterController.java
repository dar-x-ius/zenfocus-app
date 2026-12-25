package com.appdev.html.controller;

import java.util.Optional;
import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.appdev.html.service.UserService;
import com.appdev.html.service.EmailService;
import com.appdev.html.model.VerificationToken;

import jakarta.servlet.http.HttpSession;

import com.appdev.html.dao.VerificationTokenRepository;
import com.appdev.html.model.User;

@Controller
@RequestMapping("/user")
public class RegisterController {

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private UserService userService;

	@Autowired
	private VerificationTokenRepository tokenRepository;

	@Autowired
	private EmailService emailService;

	@GetMapping("/registration")
	public String registration() {
		return "registerForm";
	}

	@GetMapping("/login")
	public String login() {
		return "loginForm";
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/user/login";
	}

	@PostMapping("/validate")
	public String userValidate(@RequestParam("email") String email, @RequestParam("password") String password,
			HttpSession session, Model model) {
		Optional<User> userOptional = userService.findByEmail(email);

		if (userOptional.isEmpty()) {
			model.addAttribute("message", "User/Email does not exist");
			return "loginForm";
		}

		User user = userOptional.get();
		if (!passwordEncoder.matches(password, user.getPassword())) {
			model.addAttribute("message", "Invalid credentials");
			return "loginForm";
		}

		if (!user.isEnabled()) {
			model.addAttribute("message", "Please verify your email before logging in");
			return "loginForm";
		}

		// SUCCESS: Store the user object in the session
		session.setAttribute("loggedInUser", user);

		return "redirect:/user/dashboard";
	}

	@PostMapping("/register")
	public String userRegistration(@ModelAttribute User user, @RequestParam("confirmPassword") String confirmPassword,
			Model model) {
		System.out.println(user.getFirstname() + " " + user.getLastname());

		boolean hasErrors = false;
		if (user.getUsername() == null || user.getUsername().isBlank()) {
			model.addAttribute("usernameError", "Username is required");
			hasErrors = true;
		}
		if (user.getFirstname() == null || user.getFirstname().isBlank()) {
			model.addAttribute("firstnameError", "First name is required");
			hasErrors = true;
		}
		if (user.getLastname() == null || user.getLastname().isBlank()) {
			model.addAttribute("lastnameError", "Last name is required");
			hasErrors = true;
		}
		if (user.getEmail() == null || user.getEmail().isBlank()) {
			model.addAttribute("emailError", "Email is required");
			hasErrors = true;
		}
		if (user.getPassword() == null || user.getPassword().isBlank()) {
			model.addAttribute("passwordError", "Password is required");
			hasErrors = true;
		}
		if (user.getBirthdate() == null || user.getBirthdate().isBlank()) {
			model.addAttribute("birthdateError", "birthdate is required");
			hasErrors = true;
		}
		if (user.getGender() == null || user.getGender().isBlank()) {
			model.addAttribute("genderError", "gender is required");
			hasErrors = true;
		}
		if (userService.existByEmail(user.getEmail())) {
			model.addAttribute("message", "Email address already exists");
			return "registerForm";
		}
		if (confirmPassword == null || confirmPassword.isBlank()) {
			model.addAttribute("confirmPasswordError", "Please confirm your password");
			hasErrors = true;
		}
		if (!confirmPassword.equals(user.getPassword())) {
			model.addAttribute("confirmPasswordError", "Passwords do not match");
			hasErrors = true;
		}

		if (hasErrors) {
			return "registerForm";
		}
		if (userService.existByUsername(user.getUsername())) {
			model.addAttribute("message", "Username already exists");
			return "registerForm";
		}
		if (userService.existByEmail(user.getEmail())) {
			model.addAttribute("message", "Email address already exists");
			return "registerForm";
		}

		userService.saveUser(user);
		
		// Generate 6-digit code
		String code = String.format("%06d", new Random().nextInt(999999));
		VerificationToken token = new VerificationToken(code, user);
		tokenRepository.save(token);
		
		emailService.sendVerificationEmail(user, code);
		
		model.addAttribute("email", user.getEmail());
		return "verifyForm";
	}

	@GetMapping("/verify")
	public String verifyForm(@RequestParam(value = "email", required = false) String email, Model model) {
		model.addAttribute("email", email);
		return "verifyForm";
	}

	@PostMapping("/verify")
	public String verifyCode(@RequestParam("email") String email, @RequestParam("code") String code, Model model, RedirectAttributes redirectAttrs) {
		Optional<User> userOpt = userService.findByEmail(email);
		if (userOpt.isEmpty()) {
			model.addAttribute("message", "User not found");
			model.addAttribute("email", email);
			return "verifyForm";
		}
		
		User user = userOpt.get();
		if (user.isEnabled()) {
			redirectAttrs.addFlashAttribute("message", "Account is already verified");
			return "redirect:/user/login";
		}
		
		Optional<VerificationToken> tokenOpt = tokenRepository.findByCodeAndUser(code, user);
		if (tokenOpt.isEmpty()) {
			model.addAttribute("message", "Invalid verification code");
			model.addAttribute("email", email);
			return "verifyForm";
		}
		
		VerificationToken token = tokenOpt.get();
		if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
			model.addAttribute("message", "Verification code expired");
			model.addAttribute("email", email);
			return "verifyForm";
		}
		
		user.setEnabled(true);
		userService.updateUser(user);
		
		redirectAttrs.addFlashAttribute("message", "Account verified successfully. Please log in.");
		return "redirect:/user/login";
	}

}
