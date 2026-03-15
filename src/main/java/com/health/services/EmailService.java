//package com.health.services;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//@Service
//public class EmailService {
//    private final JavaMailSender mailSender;
//
//    public EmailService(JavaMailSender mailSender) {
//        this.mailSender = mailSender;
//    }
//    public void sendOtpEmailForVerifyEmail(String to, String otp ) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(to);
//        message.setSubject("Your HealthTrack Verification Code");
//        message.setText("Use this code to verify your email: " + otp);
//        mailSender.send(message);
//    }
//    public void sendOtpEmailForForgotPassword(String to, String otp ) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(to);
//        message.setSubject("Your HealthTrack Verification Code");
//        message.setText("Use this code to update your password: " + otp);
//        mailSender.send(message);
//    }
//}
