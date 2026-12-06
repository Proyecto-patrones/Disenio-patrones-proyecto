package com.locker.correo;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Date;
import java.util.Properties;

// Envía el correo de verdad por SMTP (Gmail) con Jakarta Mail
public class EnviadorCorreoJakarta implements EnviadorCorreo {

    private static final String TIEMPO_LIMITE_MS = "8000";

    private final Session sesion;
    private final String remitente;

    public EnviadorCorreoJakarta(String host, int puerto, String usuario, String clave, String remitente) {
        this.remitente = remitente;
        Properties p = new Properties();
        p.put("mail.smtp.host", host);
        p.put("mail.smtp.port", String.valueOf(puerto));
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.starttls.required", "true");
        p.put("mail.smtp.connectiontimeout", TIEMPO_LIMITE_MS);
        p.put("mail.smtp.timeout", TIEMPO_LIMITE_MS);
        p.put("mail.smtp.writetimeout", TIEMPO_LIMITE_MS);
        // la clave solo vive dentro del Authenticator: no se guarda en propiedades ni se imprime
        this.sesion = Session.getInstance(p, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuario, clave);
            }
        });
    }

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        try {
            MimeMessage mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(remitente));
            mensaje.setRecipient(Message.RecipientType.TO, new InternetAddress(destinatario));
            mensaje.setSubject(asunto, "UTF-8");
            mensaje.setText(cuerpo, "UTF-8");
            mensaje.setSentDate(new Date());
            Transport.send(mensaje);
        } catch (AddressException e) {
            throw new CorreoException("dirección de correo inválida", e);
        } catch (AuthenticationFailedException e) {
            throw new CorreoException("el servidor rechazó el usuario o la contraseña de aplicación", e);
        } catch (MessagingException e) {
            throw new CorreoException("no hay conexión con el servidor de correo", e);
        }
    }
}
