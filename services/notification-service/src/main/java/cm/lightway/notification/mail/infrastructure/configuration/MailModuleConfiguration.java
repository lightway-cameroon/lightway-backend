package cm.lightway.notification.mail.infrastructure.configuration;

import cm.lightway.notification.mail.application.gateways.MailSender;
import cm.lightway.notification.mail.application.gateways.MailTemplateRepository;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail.SendWelcomeEmail;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class MailModuleConfiguration {

    @Bean
    SendMail sendMail(MailSender mailSender, MailTemplateRepository templateRepository, Clock clock) {
        return new SendMail(mailSender, templateRepository, clock);
    }

    @Bean
    SendWelcomeEmail sendWelcomeEmail(SendMail sendMail) {
        return new SendWelcomeEmail(sendMail);
    }
}
