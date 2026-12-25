package com.youthconnect.youthconnect_id.email.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.youthconnect.youthconnect_id.email.service.EmailService;
import com.youthconnect.youthconnect_id.email.template.EmailTemplateRenderer;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.youth.model.YouthProfile;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private static final String SENDER_NAME = "YouthConnect - Barangay 183";
    private static final String YOUTH_EVENTS_PATH = "/youth/events";

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private EmailTemplateRenderer templateRenderer;

    @Autowired
    private SkOfficialRepo skOfficialRepo;
    
    @Autowired
    private YouthProfileRepo youthProfileRepo;

    @Value("${app.base.url}")
    private String baseUrl;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromEmail;

    @Async
    @Override
    public void sendApprovalEmail(String to, String firstName) {
        try {
            sendHtml(to, "YouthConnect - Account Approved",
                    templateRenderer.render("account-approved", values(
                    "firstName", firstName,
                    "baseUrl", baseUrl)));
        } catch (Exception e) {
            // Log error but don't fail the approval process
            log.error("Failed to send approval email", e);
        }
    }

    @Async
    @Override
    public void sendRejectionEmail(String to, String firstName, String reason) {
        try {
            sendHtml(to, "YouthConnect - Account Application Update",
                    templateRenderer.render("account-rejected", values(
                    "firstName", firstName,
                    "reason", reasonOrDefault(reason))));
        } catch (Exception e) {
            log.error("Failed to send rejection email", e);
        }
    }

    @Async
    @Override
    public void notifySkOfficialsNewUser(User user, String youthName) {
        try {
            List<String> skEmails = skOfficialRepo.findAllActiveEmails();
            
            if (skEmails.isEmpty()) {
                return;
            }

            sendHtml(skEmails.toArray(new String[0]), "YouthConnect - New User Pending Approval",
                    templateRenderer.render("new-user-pending", values(
                    "youthName", youthName,
                    "email", user.getEmail(),
                    "registeredDate", user.getCreatedAt(),
                    "baseUrl", baseUrl)));
        } catch (Exception e) {
            log.error("Failed to send notification to SK officials", e);
        }
    }

    @Override
    public void sendRegistrationConfirmationEmail(String to, String firstName) {
        try {
            sendHtml(to, "YouthConnect - Account Registration Successful!",
                    templateRenderer.render("registration-confirmation", values(
                    "firstName", firstName)));
        } catch (Exception e) {
            log.error("Failed to send registration confirmation email", e);
        }
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String firstName, String resetToken, boolean isSkOfficial) {
        try {
            String resetUrl = baseUrl + (isSkOfficial ? "/sk-official/reset-password" : "/reset-password")
                    + "?token=" + resetToken;

            sendHtml(toEmail, "YouthConnect - Password Reset Request 🔐",
                    templateRenderer.render("password-reset", values(
                    "firstName", firstName,
                    "resetUrl", resetUrl)));
        } catch (Exception e) {
            log.error("Failed to send password reset email", e);
        }
    }

    @Override
    public void sendNewEventNotification(String toEmail, String userName, String eventTitle, 
                                         String eventDescription, String eventDate, String eventLocation) {
        try {
            sendHtml(toEmail, "YouthConnect - New Event: " + eventTitle + " 🎉",
                    templateRenderer.render("event-new", values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "eventDescription", eventDescription,
                    "eventDate", eventDate,
                    "eventLocation", eventLocation,
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH)));
        } catch (Exception e) {
            log.error("Failed to send new event notification email", e);
        }
    }

    @Override
    public void sendEventStatusChangeNotification(String toEmail, String userName, String eventTitle, 
                                                  String eventDescription, String eventDate, String eventLocation, 
                                                  String newStatus) {
        try {
            String subject = switch (newStatus.toLowerCase()) {
                case "ongoing" -> "YouthConnect - Event Starting Now: " + eventTitle + " 🎉";
                case "completed" -> "YouthConnect - Thank You for Attending: " + eventTitle + " ✅";
                case "cancelled" -> "YouthConnect - Event Cancelled: " + eventTitle + " ❌";
                default -> "YouthConnect - Event Update: " + eventTitle;
            };

            sendHtml(toEmail, subject,
                    templateRenderer.render(eventStatusTemplate(newStatus), values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "eventDescription", eventDescription,
                    "eventDate", eventDate,
                    "eventLocation", eventLocation,
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH,
                    "newStatus", newStatus)));
        } catch (Exception e) {
            log.error("Failed to send event status change notification email", e);
        }
    }

    @Async
    @Override
    public void sendNewEventNotificationsAsync(List<User> users, String eventTitle, String eventDescription,
                                              String eventDate, String eventLocation) {
        for (User user : users) {
            try {
                // Get youth profile to get first name
                YouthProfile profile = 
                    youthProfileRepo.findById(user.getYouthId()).orElse(null);
                
                String firstName = profile != null && profile.getFirstName() != null ? 
                    profile.getFirstName() : "Youth Member";
                
                sendNewEventNotification(user.getEmail(), firstName, eventTitle, eventDescription, 
                                       eventDate, eventLocation);
            } catch (Exception e) {
                log.error("Could not send the notification email to user {}", user.getUserId(), e);
            }
        }
        
        log.info("New event emails handled for {} users", users.size());
    }

    @Async
    @Override
    public void sendEventStatusChangeNotificationsAsync(List<User> users, String eventTitle, String eventDescription,
                                                       String eventDate, String eventLocation, String newStatus) {
        for (User user : users) {
            try {
                // Get youth profile to get first name
                YouthProfile profile = 
                    youthProfileRepo.findById(user.getYouthId()).orElse(null);
                
                String firstName = profile != null && profile.getFirstName() != null ? 
                    profile.getFirstName() : "Youth Member";
                
                sendEventStatusChangeNotification(user.getEmail(), firstName, eventTitle, eventDescription,
                                                 eventDate, eventLocation, newStatus);
            } catch (Exception e) {
                log.error("Could not send the status change notification email to user {}", user.getUserId(), e);
            }
        }
        
        log.info("Event status emails handled for {} users", users.size());
    }

    @Async
    @Override
    public void sendTaskAssignmentNotificationAsync(String toEmail, String skOfficialName, String taskTitle,
                                                   String taskDescription, String dueDate, String assignedBy) {
        try {
            sendHtml(toEmail, "YouthConnect - New Task Assigned: " + taskTitle + " 📋",
                    templateRenderer.render("task-assigned", values(
                    "skOfficialName", skOfficialName,
                    "taskTitle", taskTitle,
                    "taskDescription", taskDescription,
                    "dueDate", dueDate,
                    "assignedBy", assignedBy,
                    "tasksUrl", baseUrl + "/sk-official/task-tracker")));
        } catch (Exception e) {
            log.error("Failed to send task assignment notification", e);
        }
    }

    @Async
    @Override
    public void sendAttendeeApprovalEmail(String toEmail, String userName, String eventTitle, String eventDate, String eventLocation) {
        try {
            sendHtml(toEmail, "YouthConnect - Event Registration Approved ✅",
                    templateRenderer.render("attendee-approved", values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "eventDate", eventDate,
                    "eventLocation", eventLocation,
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH)));
        } catch (Exception e) {
            log.error("Failed to send attendee approval email", e);
        }
    }

    @Async
    @Override
    public void sendAttendeeRejectionEmail(String toEmail, String userName, String eventTitle, String rejectionReason) {
        try {
            sendHtml(toEmail, "YouthConnect - Event Registration Update",
                    templateRenderer.render("attendee-rejected", values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "reason", reasonOrDefault(rejectionReason),
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH)));
        } catch (Exception e) {
            log.error("Failed to send attendee rejection email", e);
        }
    }

    private void sendHtml(String to, String subject, String html) throws Exception {
        sendHtml(new String[] { to }, subject, html);
    }

    private void sendHtml(String[] to, String subject, String html) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail, SENDER_NAME);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(html, true);

        mailSender.send(message);
    }

    private static String eventStatusTemplate(String newStatus) {
        return switch (newStatus.toLowerCase()) {
            case "ongoing" -> "event-ongoing";
            case "completed" -> "event-completed";
            case "cancelled" -> "event-cancelled";
            default -> "event-status-updated";
        };
    }

    private static String reasonOrDefault(String reason) {
        return reason != null && !reason.isBlank() ? reason : "Not specified";
    }

    /** Builds a map from name, value pairs. Unlike Map.of, a value may be null. */
    private static Map<String, Object> values(Object... pairs) {
        Map<String, Object> values = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            values.put((String) pairs[i], pairs[i + 1]);
        }
        return values;
    }
}
