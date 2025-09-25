package com.example.climateapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendPriceAlert(String toEmail, String productName, Double currentPrice, Double targetPrice, String productUrl) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("🔔 Alerte Prix - " + productName);
            
            String emailBody = String.format(
                "Bonjour,\n\n" +
                "Bonne nouvelle ! Le prix du produit que vous suivez a baissé !\n\n" +
                "📱 Produit: %s\n" +
                "💰 Nouveau prix: %.2f TND\n" +
                "🎯 Votre seuil: %.2f TND\n" +
                "💵 Économie: %.2f TND\n\n" +
                "🔗 Voir le produit: %s\n\n" +
                "Profitez-en vite, les prix peuvent changer !\n\n" +
                "---\n" +
                "Climatiseur Web App\n" +
                "Ceci est un message automatique, ne pas répondre.",
                productName, 
                currentPrice, 
                targetPrice,
                targetPrice - currentPrice,
                productUrl
            );
            
            message.setText(emailBody);
            message.setFrom("noreply@climatiseur-app.com");
            
            mailSender.send(message);
            System.out.println("Email d'alerte envoyé avec succès à: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email à " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void sendAlertConfirmation(String toEmail, String productName, Double targetPrice) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("✅ Alerte Prix Activée - " + productName);
            
            String emailBody = String.format(
                "Bonjour,\n\n" +
                "Votre alerte prix a été créée avec succès !\n\n" +
                "📱 Produit: %s\n" +
                "🎯 Prix seuil: %.2f TND\n\n" +
                "Nous vous enverrons un email dès que le prix descendra en dessous de votre seuil.\n\n" +
                "---\n" +
                "Climatiseur Web App\n" +
                "Pour désactiver cette alerte, contactez-nous.",
                productName, 
                targetPrice
            );
            
            message.setText(emailBody);
            message.setFrom("noreply@climatiseur-app.com");
            
            mailSender.send(message);
            System.out.println("Email de confirmation envoyé avec succès à: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email de confirmation à " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
