package com.youthconnect.youthconnect_id.email.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            System.out.println("📧 Building approval email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + to);
            System.out.println("Subject: YouthConnect - Account Approved");
            
            System.out.println("📤 Sending approval email via SMTP...");
            sendHtml(to, "YouthConnect - Account Approved",
                    templateRenderer.render("account-approved", values(
                    "firstName", firstName,
                    "baseUrl", baseUrl)));
            System.out.println("✅ Approval email sent successfully!");
        } catch (Exception e) {
            // Log error but don't fail the approval process
            System.err.println("❌ Failed to send approval email: " + e.getMessage());
            e.printStackTrace();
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
            System.err.println("Failed to send rejection email: " + e.getMessage());
            e.printStackTrace();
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
            System.err.println("Failed to send notification to SK officials: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendRegistrationConfirmationEmail(String to, String firstName) {
        try {
            System.out.println("📧 Building registration confirmation email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + to);
            System.out.println("Subject: YouthConnect - Account Registration Successful!");
            
            System.out.println("📤 Sending email via SMTP...");
            sendHtml(to, "YouthConnect - Account Registration Successful!",
                    templateRenderer.render("registration-confirmation", values(
                    "firstName", firstName)));
            System.out.println("✅ Email sent successfully!");
        } catch (Exception e) {
            System.err.println("❌ Failed to send registration confirmation email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String firstName, String resetToken, boolean isSkOfficial) {
        try {
            System.out.println("🔐 Building password reset email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + toEmail);
            System.out.println("Subject: YouthConnect - Password Reset Request");
            
            String resetUrl = baseUrl + (isSkOfficial ? "/sk-official/reset-password" : "/reset-password")
                    + "?token=" + resetToken;

            System.out.println("📤 Sending password reset email via SMTP...");
            sendHtml(toEmail, "YouthConnect - Password Reset Request 🔐",
                    templateRenderer.render("password-reset", values(
                    "firstName", firstName,
                    "resetUrl", resetUrl)));
            System.out.println("✅ Password reset email sent successfully!");

        } catch (Exception e) {
            System.err.println("❌ Failed to send password reset email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendNewEventNotification(String toEmail, String userName, String eventTitle, 
                                         String eventDescription, String eventDate, String eventLocation) {
        try {
            System.out.println("📧 Building new event notification email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + toEmail);
            System.out.println("Subject: New Event: " + eventTitle);
            
            System.out.println("📤 Sending new event notification email via SMTP...");
            sendHtml(toEmail, "YouthConnect - New Event: " + eventTitle + " 🎉",
                    templateRenderer.render("event-new", values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "eventDescription", eventDescription,
                    "eventDate", eventDate,
                    "eventLocation", eventLocation,
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH)));
            System.out.println("✅ New event notification email sent successfully!");

        } catch (Exception e) {
            System.err.println("❌ Failed to send new event notification email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendEventStatusChangeNotification(String toEmail, String userName, String eventTitle, 
                                                  String eventDescription, String eventDate, String eventLocation, 
                                                  String newStatus) {
        try {
            System.out.println("📧 Building event status change notification email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + toEmail);
            System.out.println("Status: " + newStatus);
            
            String subject = switch (newStatus.toLowerCase()) {
                case "ongoing" -> "YouthConnect - Event Starting Now: " + eventTitle + " 🎉";
                case "completed" -> "YouthConnect - Thank You for Attending: " + eventTitle + " ✅";
                case "cancelled" -> "YouthConnect - Event Cancelled: " + eventTitle + " ❌";
                default -> "YouthConnect - Event Update: " + eventTitle;
            };

            System.out.println("📤 Sending event status change notification email via SMTP...");
            sendHtml(toEmail, subject,
                    templateRenderer.render(eventStatusTemplate(newStatus), values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "eventDescription", eventDescription,
                    "eventDate", eventDate,
                    "eventLocation", eventLocation,
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH,
                    "newStatus", newStatus)));
            System.out.println("✅ Event status change notification email sent successfully!");

        } catch (Exception e) {
            System.err.println("❌ Failed to send event status change notification email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    @Override
    public void sendNewEventNotificationsAsync(List<User> users, String eventTitle, String eventDescription,
                                              String eventDate, String eventLocation) {
        System.out.println("🚀 [ASYNC] Starting bulk event notification sending in background thread...");
        System.out.println("📧 [ASYNC] Sending event notifications to " + users.size() + " approved users");
        
        int successCount = 0;
        int failCount = 0;
        
        for (User user : users) {
            try {
                // Get youth profile to get first name
                YouthProfile profile = 
                    youthProfileRepo.findById(user.getYouthId()).orElse(null);
                
                String firstName = profile != null && profile.getFirstName() != null ? 
                    profile.getFirstName() : "Youth Member";
                
                sendNewEventNotification(user.getEmail(), firstName, eventTitle, eventDescription, 
                                       eventDate, eventLocation);
                successCount++;
            } catch (Exception e) {
                failCount++;
                System.err.println("❌ [ASYNC] Failed to send notification to " + user.getEmail() + ": " + e.getMessage());
            }
        }
        
        System.out.println("📊 [ASYNC] Event notification complete: " + successCount + " sent, " + failCount + " failed");
    }

    @Async
    @Override
    public void sendEventStatusChangeNotificationsAsync(List<User> users, String eventTitle, String eventDescription,
                                                       String eventDate, String eventLocation, String newStatus) {
        System.out.println("🚀 [ASYNC] Starting bulk status change notification sending in background thread...");
        System.out.println("📧 [ASYNC] Sending status change (" + newStatus + ") notifications to " + users.size() + " users");
        
        int successCount = 0;
        int failCount = 0;
        
        for (User user : users) {
            try {
                // Get youth profile to get first name
                YouthProfile profile = 
                    youthProfileRepo.findById(user.getYouthId()).orElse(null);
                
                String firstName = profile != null && profile.getFirstName() != null ? 
                    profile.getFirstName() : "Youth Member";
                
                sendEventStatusChangeNotification(user.getEmail(), firstName, eventTitle, eventDescription,
                                                 eventDate, eventLocation, newStatus);
                successCount++;
            } catch (Exception e) {
                failCount++;
                System.err.println("❌ [ASYNC] Failed to send status change notification to " + user.getEmail() + ": " + e.getMessage());
            }
        }
        
        System.out.println("📊 [ASYNC] Status change notification complete: " + successCount + " sent, " + failCount + " failed");
    }

    @Async
    @Override
    public void sendTaskAssignmentNotificationAsync(String toEmail, String skOfficialName, String taskTitle,
                                                   String taskDescription, String dueDate, String assignedBy) {
        try {
            System.out.println("🚀 [ASYNC] Sending task assignment notification in background...");
            System.out.println("📧 To: " + toEmail);
            System.out.println("📋 Task: " + taskTitle);
            
            sendHtml(toEmail, "YouthConnect - New Task Assigned: " + taskTitle + " 📋",
                    templateRenderer.render("task-assigned", values(
                    "skOfficialName", skOfficialName,
                    "taskTitle", taskTitle,
                    "taskDescription", taskDescription,
                    "dueDate", dueDate,
                    "assignedBy", assignedBy,
                    "tasksUrl", baseUrl + "/sk-official/task-tracker")));
            System.out.println("✅ [ASYNC] Task assignment notification sent successfully!");

        } catch (Exception e) {
            System.err.println("❌ [ASYNC] Failed to send task assignment notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    @Override
    public void sendAttendeeApprovalEmail(String toEmail, String userName, String eventTitle, String eventDate, String eventLocation) {
        try {
            System.out.println("📧 Building attendee approval email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + toEmail);
            System.out.println("Event: " + eventTitle);
            
            System.out.println("📤 Sending attendee approval email via SMTP...");
            sendHtml(toEmail, "YouthConnect - Event Registration Approved ✅",
                    templateRenderer.render("attendee-approved", values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "eventDate", eventDate,
                    "eventLocation", eventLocation,
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH)));
            System.out.println("✅ Attendee approval email sent successfully!");

        } catch (Exception e) {
            System.err.println("❌ Failed to send attendee approval email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    @Override
    public void sendAttendeeRejectionEmail(String toEmail, String userName, String eventTitle, String rejectionReason) {
        try {
            System.out.println("📧 Building attendee rejection email...");
            System.out.println("From: " + fromEmail);
            System.out.println("To: " + toEmail);
            System.out.println("Event: " + eventTitle);
            
            System.out.println("📤 Sending attendee rejection email via SMTP...");
            sendHtml(toEmail, "YouthConnect - Event Registration Update",
                    templateRenderer.render("attendee-rejected", values(
                    "userName", userName,
                    "eventTitle", eventTitle,
                    "reason", reasonOrDefault(rejectionReason),
                    "eventsUrl", baseUrl + YOUTH_EVENTS_PATH)));
            System.out.println("✅ Attendee rejection email sent successfully!");

        } catch (Exception e) {
            System.err.println("❌ Failed to send attendee rejection email: " + e.getMessage());
            e.printStackTrace();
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
