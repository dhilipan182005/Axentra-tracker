/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.mail.SimpleMailMessage
 *  org.springframework.mail.javamail.JavaMailSender
 *  org.springframework.mail.javamail.JavaMailSenderImpl
 *  org.springframework.stereotype.Service
 */
package jjcet.attendance.service;

import java.util.Properties;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    @Value(value="${spring.mail.host:}")
    private String smtpHost;
    @Value(value="${spring.mail.port:587}")
    private int smtpPort;
    @Value(value="${spring.mail.username:}")
    private String smtpUsername;
    @Value(value="${spring.mail.password:}")
    private String smtpPassword;
    @Value(value="${app.mail.from:noreply@jjcet.ac.in}")
    private String mailFrom;
    private JavaMailSender mailSender;

    private synchronized JavaMailSender getMailSender() {
        if (this.mailSender != null) {
            return this.mailSender;
        }
        if (this.smtpHost == null || this.smtpHost.trim().isEmpty()) {
            return null;
        }
        JavaMailSenderImpl impl = new JavaMailSenderImpl();
        impl.setHost(this.smtpHost.trim());
        impl.setPort(this.smtpPort);
        if (this.smtpUsername != null && !this.smtpUsername.trim().isEmpty()) {
            impl.setUsername(this.smtpUsername.trim());
            impl.setPassword(this.smtpPassword);
        }
        Properties props = impl.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(this.smtpUsername != null && !this.smtpUsername.trim().isEmpty()));
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "false");
        this.mailSender = impl;
        return this.mailSender;
    }

    public void sendEmail(String to, String subject, String body) {
        JavaMailSender sender = this.getMailSender();
        if (sender == null) {
            log.info("Mail not configured");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(this.mailFrom);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
            log.info("Email sent successfully to registered recipient");
        }
        catch (Exception e) {
            log.warn("Failed to send email: {}", (Object)e.getMessage());
        }
    }
}
