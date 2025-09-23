package com.example.dailydocs.service;

import org.springframework.core.io.FileSystemResource;
import java.io.File;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    
    private JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendHtmlEmail(String from, String to, String subject, String htmlBody) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            mimeMessageHelper.setFrom(from);
            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setSubject(subject);
            mimeMessageHelper.setText(htmlBody, true); // true indica que el contenido es HTML

        // 🔹 Adjuntar la imagen como recurso inline con un "cid"
        FileSystemResource logo = new FileSystemResource(new File("src/main/resources/static/image.png"));
        mimeMessageHelper.addInline("logoImage", logo);

            mailSender.send(mimeMessage);
            System.out.println("Correo electrónico HTML enviado correctamente.");
        } catch (MessagingException e) {
            System.out.println("Error al enviar el correo electrónico HTML: " + e.getMessage());
            // Manejar la excepción apropiadamente
        }
    }



}
