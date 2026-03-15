//package com.health.services;
//
//import java.io.IOException;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import com.sendgrid.Method;
//import com.sendgrid.Request;
//import com.sendgrid.Response; // Added to check the result
//import com.sendgrid.SendGrid;
//import com.sendgrid.helpers.mail.Mail;
//import com.sendgrid.helpers.mail.objects.Content; // Corrected Import
//import com.sendgrid.helpers.mail.objects.Email;
//
//@Service
//public class SendGridEmailService {
//
//    @Value("${sendgrid.api.key}")
//    private String apiKey;
//
//    @Value("${email.from}")
//    private String FROM_EMAIL; 
//
//    public void sendOtpEmailForVerifyEmail(String toEmail, String otp) throws IOException {
//    	String subject="Verify Your Email";
//    	String body="Use this OTP to verify your email :"+otp;
//        Email from = new Email(FROM_EMAIL);
//        Email to = new Email(toEmail);
//        
//        // Use "text/plain" for simple text or "text/html" for templates
//        Content content = new Content("text/html", body); 
//        Mail mail = new Mail(from, subject, to, content);
//
//        SendGrid sg = new SendGrid(apiKey);
//        Request request = new Request();
//        
//        try {
//            request.setMethod(Method.POST);
//            request.setEndpoint("mail/send");
//            request.setBody(mail.build());
//            
//            Response response = sg.api(request);
//            
//            // Log the status code (202 means Accepted/Success)
//            System.out.println("Email Status Code: " + response.getStatusCode());
//            
//        } catch (IOException ex) {
//            System.err.println("Error sending email:  " + ex.getMessage());
//            throw ex;
//        }
//    }
//    
//    public void sendOtpEmailForForgotPassword(String toEmail, String otp) throws IOException {
//    	String subject="Reset Your Password";
//    	String body="Use this OTP to update your password  :"+otp;
//        Email from = new Email(FROM_EMAIL);
//        Email to = new Email(toEmail);
//        
//        // Use "text/plain" for simple text or "text/html" for templates
//        Content content = new Content("text/html", body); 
//        Mail mail = new Mail(from, subject, to, content);
//
//        SendGrid sg = new SendGrid(apiKey);
//        Request request = new Request();
//        
//        try {
//            request.setMethod(Method.POST);
//            request.setEndpoint("mail/send");
//            request.setBody(mail.build());
//            
//            Response response = sg.api(request);
//            
//            // Log the status code (202 means Accepted/Success)
//            System.out.println("Email Status Code: " + response.getStatusCode());
//            
//        } catch (IOException ex) {
//            System.err.println("Error sending email: " + ex.getMessage());
//            throw ex;
//        }
//    }
//   
//
//}