package com.danphe.rivo.service.internal.safety;

import com.danphe.rivo.common.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PlayerReportNotifier {
  private static final Logger log = LoggerFactory.getLogger(PlayerReportNotifier.class);
  private final AppConfig config;
  private final JavaMailSender sender;
  private final String inbox;

  public PlayerReportNotifier(AppConfig config, JavaMailSender sender,
      @Value("${RIVO_MODERATION_EMAIL:${RIVO_PRIVACY_EMAIL:}}") String inbox) {
    this.config = config;
    this.sender = sender;
    this.inbox = inbox.strip();
  }

  @TransactionalEventListener
  public void afterReport(PlayerSafetyServiceImpl.ReportReceived event) {
    if (inbox.isEmpty() || !config.isEmailConfigured()) {
      log.warn("Rivo report {} awaits review in the moderation queue", event.id());
      return;
    }
    SimpleMailMessage email = new SimpleMailMessage();
    email.setFrom(config.getEmailFrom());
    email.setTo(inbox);
    email.setSubject("New Rivo player report");
    email.setText("Report " + event.id() + " (" + event.reason() + ") is pending review.");
    try {
      sender.send(email);
    } catch (MailException error) {
      log.warn("Could not email Rivo report {}. It remains in the moderation queue.", event.id());
    }
  }
}
