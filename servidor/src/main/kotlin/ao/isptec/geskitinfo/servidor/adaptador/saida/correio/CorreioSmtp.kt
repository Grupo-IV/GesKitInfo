package ao.isptec.geskitinfo.servidor.adaptador.saida.correio

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.Correio
import ao.isptec.geskitinfo.servidor.configuracao.Propriedades
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.ObjectProvider
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component

/** Envia por SMTP se `spring.mail.host` estiver definido; caso contrário, regista o email no log. */
@Component
class CorreioSmtp(private val smtp: ObjectProvider<JavaMailSender>, private val propriedades: Propriedades) : Correio {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun enviar(para: List<String>, assunto: String, texto: String) {
        val emissor = smtp.ifAvailable
        if (emissor == null) {
            log.info("Email (SMTP não configurado) para {}: {}\n{}", para, assunto, texto)
            return
        }
        emissor.send(SimpleMailMessage().apply {
            from = propriedades.emailRemetente
            setTo(*para.toTypedArray())
            subject = assunto
            text = texto
        })
    }
}
