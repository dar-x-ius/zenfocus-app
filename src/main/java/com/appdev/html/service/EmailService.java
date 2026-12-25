package com.appdev.html.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.appdev.html.model.User;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderAddress;

    public void sendVerificationEmail(User user, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(user.getEmail());
        message.setSubject("Registration Verification Code");
        message.setText("Hello " + user.getFirstname() + ",\n\n" +
                "Your verification code is: " + code + "\n\n" +
                "Please enter this code on the verification page to enable your account. This code expires in 15 minutes.\n\n" +
                "Thank you!");
        
        mailSender.send(message);
    }
}
