package com.example.ProcureAI.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class EmailConfigurationService {

    @Value("${mail.sender.host}")
    String host;
    @Value("${mail.sender.port}")
    int port;
    @Value("${mail.sender.username}")
    String username;
    @Value("${mail.sender.password}")
    String password;

    /* The below method to used to send mail config */
    public JavaMailSenderImpl mailConfiguration(){
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        return mailSender;
    }

    // Often IMAP servers use a slightly different host (e.g., imap.gmail.com vs smtp.gmail.com)
    public Properties getImapProperties() {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");

        // If yours are identical, using 'host' is perfect.
        props.put("mail.imaps.host", host);
        props.put("mail.imaps.port", "993");
        props.put("mail.imaps.ssl.enable", "true");
        return props;
    }

    public String getHost() {
        return host;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
