package com.danphe.rivo.service.internal.config;

import com.danphe.rivo.common.config.AppConfig;
import java.util.Properties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class MailConfig {

  private final AppConfig appConfig;

  public MailConfig(AppConfig appConfig) {
    this.appConfig = appConfig;
  }

  @Bean
  public JavaMailSender javaMailSender() {
    JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
    int port = appConfig.getEmailPort();
    boolean implicitTls = port == 465;
    boolean startTls = !implicitTls && appConfig.isEmailUseTls();
    mailSender.setHost(appConfig.getEmailHost());
    mailSender.setPort(port);
    mailSender.setUsername(appConfig.getEmailUsername());
    mailSender.setPassword(appConfig.getEmailPassword());
    mailSender.setDefaultEncoding("UTF-8");

    Properties props = mailSender.getJavaMailProperties();
    props.put("mail.transport.protocol", "smtp");
    props.setProperty("mail.smtp.auth", Boolean.toString(appConfig.isEmailAuth()));
    props.setProperty("mail.smtp.ssl.enable", Boolean.toString(implicitTls));
    props.setProperty("mail.smtp.starttls.enable", Boolean.toString(startTls));
    props.setProperty("mail.smtp.starttls.required", Boolean.toString(startTls));
    props.setProperty("mail.smtp.ssl.checkserveridentity", "true");
    props.put("mail.smtp.connectiontimeout", "10000");
    props.put("mail.smtp.timeout", "10000");
    props.put("mail.smtp.writetimeout", "10000");
    return mailSender;
  }
}
