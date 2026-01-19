package com.fst.AppVenteEnLigne.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.backend.url:http://localhost:8080}")
    private String backendUrl;

    public void sendRegistrationNotification(String userName, String userEmail, Long userId) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo("mouakharyasmine@gmail.com");
            helper.setSubject(" Nouvel utilisateur en attente : " + userName);

            // ✅ Email HTML avec LIENS directs (GET) 
            String htmlContent = "<!DOCTYPE html>" +
                "<html >" +
                
                
                "<body>" +
                "    <div class='container'>" +
                "        <h2> Nouvelle Inscription en Attente</h2>" +
                "        <p>Bonjour SuperAdmin,</p>" +
                "        <p>Un nouvel utilisateur s'est inscrit et attend l'affectation d'un rôle :</p>" +
                "        " +
                "        <div class='user-info'>" +
                "            <p><strong> Nom :</strong> " + userName + "</p>" +
                "            <p><strong> Email :</strong> " + userEmail + "</p>" +
                "            <p><strong> ID Utilisateur :</strong> " + userId + "</p>" +
                "        </div>" +
                "        " +
                "        <div class='action-section'>" +
                "            <h3> Choisissez le rôle à affecter :</h3>" +
                          
                "            <div class='button-group'>" +
                "                <a href='" + backendUrl + "/users/approve/" + userId + "?roleId=2' class='btn btn-admin'>" +
                "                    <span class='icon'>👨‍💼</span> Affecter comme ADMIN" +
                "                </a>" +
                "                <a href='" + backendUrl + "/users/approve/" + userId + "?roleId=3' class='btn btn-client'>" +
                "                    <span class='icon'>🛍️</span> Affecter comme CLIENT" +
                "                </a>" +
                "            </div>" +
                "        </div>" +
               
                   
                "        <div class='footer'>" +
                "            <p>Pour Elles by BM </p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de notification", e);
        }
    }

   
}