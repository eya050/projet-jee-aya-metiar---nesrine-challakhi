package com.driveelite.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Utility class to send emails using JavaMail API.
 * SMTP configuration is loaded from email.properties on the classpath.
 */
public class EmailUtil {

    private static final Logger logger = LoggerFactory.getLogger(EmailUtil.class);
    private static String senderEmail;
    private static String senderPassword;
    private static Properties mailProperties;

    static {
        try {
            Properties config = new Properties();
            try (InputStream is = EmailUtil.class.getClassLoader().getResourceAsStream("email.properties")) {
                if (is == null) {
                    throw new RuntimeException("email.properties not found on classpath!");
                }
                config.load(is);
            }

            senderEmail    = config.getProperty("mail.sender.email");
            senderPassword = config.getProperty("mail.sender.password");

            mailProperties = new Properties();
            mailProperties.put("mail.smtp.auth", config.getProperty("mail.smtp.auth", "true"));
            mailProperties.put("mail.smtp.starttls.enable", config.getProperty("mail.smtp.starttls.enable", "true"));
            mailProperties.put("mail.smtp.host", config.getProperty("mail.smtp.host", "smtp.gmail.com"));
            mailProperties.put("mail.smtp.port", config.getProperty("mail.smtp.port", "587"));

            logger.info("[DriveElite] Email configuration loaded successfully.");
        } catch (IOException e) {
            logger.error("ERROR: Failed to load email.properties.", e);
        }
    }

    public static void sendEmail(String recipientEmail, String subject, String messageBody) throws MessagingException {
        Session session = Session.getInstance(mailProperties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(senderEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
        message.setSubject(subject);
        message.setText(messageBody);

        Transport.send(message);
        logger.info("Email sent successfully to: {}", recipientEmail);
    }
}
