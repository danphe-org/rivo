package com.danphe.rivo.service.internal.otp.sender;

import com.danphe.rivo.common.config.AppConfig;
import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.otp.OtpPurpose;
import com.danphe.rivo.service.api.OtpSender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component("emailOtpSender")
@Primary
public class EmailOtpSender implements OtpSender {

  private static final Logger log = LoggerFactory.getLogger(EmailOtpSender.class);
  private static final String DISPATCH_ERROR = "Unable to send verification email. Please try again.";

  private final AppConfig appConfig;
  private final JavaMailSender mailSender;
  private final LoggingOtpSender loggingOtpSender;

  public EmailOtpSender(
      AppConfig appConfig,
      JavaMailSender mailSender,
      LoggingOtpSender loggingOtpSender) {
    this.appConfig = appConfig;
    this.mailSender = mailSender;
    this.loggingOtpSender = loggingOtpSender;
  }

  @Override
  public void sendOtp(String identifier, String plainOtp, OtpPurpose purpose) {
    boolean passwordReset = purpose == OtpPurpose.PASSWORD_RESET;
    if (!appConfig.isEmailConfigured()) {
      if (appConfig.isDevelopment() && !passwordReset) {
        loggingOtpSender.sendOtp(identifier, plainOtp, purpose);
        return;
      }
      log.error("Cannot send OTP email because the SMTP host is missing");
      throw new AppException(DISPATCH_ERROR);
    }

    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(appConfig.getEmailFrom(), "Rivo");
      helper.setTo(identifier);
      helper.setSubject(passwordReset ? "Rivo password reset code" : "Rivo - Verification Code");
      helper.setText(buildHtmlEmail(plainOtp, passwordReset), true);
      mailSender.send(message);
      if (!passwordReset) log.info("OTP verification email sent to {}", identifier);
    } catch (MailException | MessagingException | UnsupportedEncodingException e) {
      if (passwordReset) {
        log.warn("Password reset email delivery failed ({})", e.getClass().getSimpleName());
      } else {
        log.error("Failed to send OTP email to {}: {}", identifier, e.getMessage(), e);
      }
      throw new AppException(DISPATCH_ERROR);
    }
  }

  private String buildHtmlEmail(String otp, boolean passwordReset) {
    String title = passwordReset ? "Reset your password" : "Verify Your Account";
    String instructions = passwordReset
        ? "Enter this code in Rivo to reset your password."
        : "Please use the verification code below to complete your registration:";
    return "<div style=\"font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 24px; border: 1px solid #e2e8f0; border-radius: 8px; background-color: #ffffff;\">"
        + "<h2 style=\"color: #0f172a; margin-top: 0;\">" + title + "</h2>"
        + "<p style=\"color: #334155; font-size: 15px; line-height: 1.5;\">" + instructions + "</p>"
        + "<div style=\"background-color: #f1f5f9; padding: 18px; text-align: center; border-radius: 6px; margin: 24px 0;\">"
        + "<span style=\"font-size: 32px; font-weight: 700; letter-spacing: 6px; color: #2563eb;\">" + otp + "</span>"
        + "</div>"
        + "<p style=\"color: #64748b; font-size: 13px; line-height: 1.5;\">This code is valid for 5 minutes. If you did not request this code, you can safely ignore this email.</p>"
        + "<hr style=\"border: none; border-top: 1px solid #e2e8f0; margin: 24px 0;\">"
        + "<p style=\"color: #94a3b8; font-size: 12px; margin-bottom: 0; text-align: center;\">&copy; Rivo. All rights reserved.</p>"
        + "</div>";
  }
}
