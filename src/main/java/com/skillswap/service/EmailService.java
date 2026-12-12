package com.skillswap.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender sender;
    public EmailService(JavaMailSender sender){this.sender=sender;}
    @Value("${spring.mail.username:}") private String from;
    public void send(String to,String subject,String body){
        if(from==null || from.isBlank()) return; // email is disabled until SMTP credentials are configured
        SimpleMailMessage m=new SimpleMailMessage();
        m.setFrom(from); m.setTo(to); m.setSubject(subject); m.setText(body); sender.send(m);
    }
}
