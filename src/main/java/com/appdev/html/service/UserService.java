package com.appdev.html.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.appdev.html.dao.UserRepository;
import com.appdev.html.model.User;

@Service
public class UserService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public void saveUser(User user) {
		String passwordHashed = passwordEncoder.encode(user.getPassword());
		user.setPassword(passwordHashed);
		userRepository.save(user);

	}

	public boolean existByEmail(String email) {
		return userRepository.existsByEmail(email);

	}
	
	public boolean existByUsername(String username) {
		return userRepository.existsByUsername(username);
	}

	public Optional<User> findByEmail(String email) {
		// TODO Auto-generated method stub
		return userRepository.findByEmail(email);
	}

	public void updateUser(User user) {
		userRepository.save(user);
	}

	public boolean checkPassword(User user, String rawPassword) {
		return passwordEncoder.matches(rawPassword, user.getPassword());
	}

	public void updatePassword(User user, String newPassword) {
		String passwordHashed = passwordEncoder.encode(newPassword);
		user.setPassword(passwordHashed);
		userRepository.save(user);
	}

}
