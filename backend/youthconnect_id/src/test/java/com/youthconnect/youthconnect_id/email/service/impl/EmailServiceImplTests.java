package com.youthconnect.youthconnect_id.email.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import com.youthconnect.youthconnect_id.email.service.EmailService;
import com.youthconnect.youthconnect_id.email.template.EmailTemplateRenderer;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

/**
 * The service only logs its failures, so a broken template would go unnoticed.
 * These tests send every kind of email and check the result.
 */
class EmailServiceImplTests {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final SkOfficialRepo skOfficialRepo = mock(SkOfficialRepo.class);
    private final YouthProfileRepo youthProfileRepo = mock(YouthProfileRepo.class);
    private final EmailServiceImpl emailService = new EmailServiceImpl();

    @BeforeEach
    void setUp() {
        when(mailSender.createMimeMessage())
                .thenAnswer(call -> new MimeMessage(Session.getInstance(new Properties())));
        when(skOfficialRepo.findAllActiveEmails()).thenReturn(List.of("sk@test.local"));
        when(youthProfileRepo.findById(anyInt())).thenReturn(Optional.empty());

        ReflectionTestUtils.setField(emailService, "mailSender", mailSender);
        ReflectionTestUtils.setField(emailService, "skOfficialRepo", skOfficialRepo);
        ReflectionTestUtils.setField(emailService, "youthProfileRepo", youthProfileRepo);
        ReflectionTestUtils.setField(emailService, "templateRenderer", new EmailTemplateRenderer());
        ReflectionTestUtils.setField(emailService, "baseUrl", "http://app.test");
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@test.local");
    }

    static Stream<Arguments> emails() {
        User user = new User();
        user.setEmail("youth@test.local");
        user.setCreatedAt(LocalDateTime.of(2030, 1, 2, 3, 4));

        return Stream.of(
                email("account approved", "http://app.test/login",
                        s -> s.sendApprovalEmail("to@test.local", "Ana")),
                email("account rejected", "Not specified",
                        s -> s.sendRejectionEmail("to@test.local", "Ana", " ")),
                email("new user pending", "youth@test.local",
                        s -> s.notifySkOfficialsNewUser(user, "Ana")),
                email("registration confirmation", "Ana",
                        s -> s.sendRegistrationConfirmationEmail("to@test.local", "Ana")),
                email("escaped user input", "&lt;b&gt;Ana&lt;/b&gt;",
                        s -> s.sendRegistrationConfirmationEmail("to@test.local", "<b>Ana</b>")),
                email("youth password reset", "http://app.test/reset-password?token=abc",
                        s -> s.sendPasswordResetEmail("to@test.local", "Ana", "abc", false)),
                email("SK official password reset", "http://app.test/sk-official/reset-password?token=abc",
                        s -> s.sendPasswordResetEmail("to@test.local", "Ana", "abc", true)),
                email("new event", "Cleanup $1 100%",
                        s -> s.sendNewEventNotificationsAsync(List.of(user), "Cleanup $1 100%", null, "TBA", "Hall")),
                email("event ongoing", "Event Starting Now!", eventStatus(user, "Ongoing")),
                email("event completed", "Thank You for Participating!", eventStatus(user, "Completed")),
                email("event cancelled", "Event Cancelled", eventStatus(user, "Cancelled")),
                email("other event status", "Postponed", eventStatus(user, "Postponed")),
                email("task assigned", "http://app.test/sk-official/task-tracker",
                        s -> s.sendTaskAssignmentNotificationAsync("to@test.local", "Ben", "Host", null, "TBA", "Cara")),
                email("attendee approved", "http://app.test/youth/events",
                        s -> s.sendAttendeeApprovalEmail("to@test.local", "Ana", "Cleanup", "TBA", "Hall")),
                email("attendee rejected", "Event is full",
                        s -> s.sendAttendeeRejectionEmail("to@test.local", "Ana", "Cleanup", "Event is full")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("emails")
    void sendsCompleteEmail(String name, String expectedText, Consumer<EmailService> send) throws Exception {
        send.accept(emailService);

        ArgumentCaptor<MimeMessage> sent = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(sent.capture());
        assertThat(htmlOf(sent.getValue()))
                .contains(expectedText)
                .doesNotContain("{{");
    }

    @Test
    void sendsNothingWithoutActiveSkOfficials() {
        when(skOfficialRepo.findAllActiveEmails()).thenReturn(List.of());

        emailService.notifySkOfficialsNewUser(new User(), "Ana");

        verify(mailSender, never()).createMimeMessage();
    }

    private static Arguments email(String name, String expectedText, Consumer<EmailService> send) {
        return Arguments.of(name, expectedText, send);
    }

    private static Consumer<EmailService> eventStatus(User user, String status) {
        return s -> s.sendEventStatusChangeNotificationsAsync(
                List.of(user), "Cleanup", "Bring gloves", "TBA", "Hall", status);
    }

    private static String htmlOf(MimeMessage message) throws Exception {
        MimeMultipart mixed = (MimeMultipart) message.getContent();
        MimeMultipart related = (MimeMultipart) mixed.getBodyPart(0).getContent();
        ByteArrayOutputStream html = new ByteArrayOutputStream();
        related.getBodyPart(0).getDataHandler().writeTo(html);
        return html.toString(StandardCharsets.UTF_8);
    }
}
