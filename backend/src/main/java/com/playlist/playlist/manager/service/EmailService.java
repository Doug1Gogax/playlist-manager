
package com.playlist.playlist.manager.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Profile("dev")
public class EmailService {

    private final JavaMailSender mailSender;
    private final String remetente;
    private final int validadeMinutos;

    public EmailService(
            JavaMailSender mailSender,

            @Value("${app.recuperacao-senha.remetente}")
            String remetente,

            @Value("${app.recuperacao-senha.validade-minutos:15}")
            int validadeMinutos) {

        this.mailSender = mailSender;
        this.remetente = remetente;
        this.validadeMinutos = validadeMinutos;
    }

    public void enviarEmailRecuperacao(
            String destinatario,
            String nome,
            String linkRecuperacao) {

        SimpleMailMessage mensagem =
                new SimpleMailMessage();

        mensagem.setFrom(remetente);
        mensagem.setTo(destinatario);

        mensagem.setSubject(
                "Playlist Manager - Recuperação de senha"
        );

        mensagem.setText("""
                Olá, %s!

                Recebemos uma solicitação de recuperação
                de senha para sua conta no Playlist Manager.

                Para redefinir sua senha, acesse:

                %s

                Este link possui validade de %d minutos
                e poderá ser utilizado somente uma vez.

                Caso não tenha solicitado a recuperação,
                ignore este e-mail.

                Atenciosamente,
                Equipe Playlist Manager
                """.formatted(
                    nome,
                    linkRecuperacao,
                    validadeMinutos
                ));

        mailSender.send(mensagem);
    }
}
