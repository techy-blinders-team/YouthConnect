package com.youthconnect.youthconnect_id.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.youthconnect.youthconnect_id.concern.enums.ConcernStatus;
import com.youthconnect.youthconnect_id.concern.enums.ConcernType;
import com.youthconnect.youthconnect_id.concern.model.Concern;
import com.youthconnect.youthconnect_id.concern.repository.ConcernRepo;
import com.youthconnect.youthconnect_id.event.model.Event;
import com.youthconnect.youthconnect_id.event.repository.EventRepo;
import com.youthconnect.youthconnect_id.notification.model.Notification;
import com.youthconnect.youthconnect_id.notification.repository.NotificationRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;
import com.youthconnect.youthconnect_id.youth.model.YouthProfile;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;

class OwnDataAccessTests extends ApiTestSupport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private YouthProfileRepo youthProfileRepo;

    @Autowired
    private ConcernRepo concernRepo;

    @Autowired
    private NotificationRepo notificationRepo;

    @Autowired
    private EventRepo eventRepo;

    private User owner;
    private User otherYouth;
    private int concernId;
    private int notificationId;
    private int eventId;

    @BeforeEach
    void setUp() {
        owner = createYouth("owner@test.local");
        otherYouth = createYouth("other@test.local");
        jdbcTemplate.update("insert into tbl_sk_official (admin_id, email, password_hash, is_active) values (?, ?, 'hash', true)",
                owner.getUserId(), "official@test.local");

        Concern concern = new Concern();
        concern.setYouthId(owner.getYouthId());
        concern.setTypeOfConcern(ConcernType.COMMUNITY_CONCERN);
        concern.setTitle("Title");
        concern.setStatus(ConcernStatus.OPEN);
        concern.setCreatedAt(LocalDateTime.now());
        concernId = concernRepo.saveAndFlush(concern).getConcernId();

        notificationId = notificationRepo.saveAndFlush(
                new Notification(owner.getUserId(), owner.getYouthId(), "Title", "Message", "NEW_EVENT"))
                .getNotificationId();

        Event event = new Event();
        event.setTitle("Event");
        event.setDescription("Description");
        event.setLocation("Hall");
        event.setStatus("Upcoming");
        event.setEventDate(LocalDateTime.now());
        event.setCreatedAt(LocalDateTime.now());
        event.setCreatedByAdminId(1);
        eventId = eventRepo.saveAndFlush(event).getEventId();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "GET    | /api/youth/profile/{youth}                    |",
            "GET    | /api/concerns/youth/{youth}                   |",
            "POST   | /api/concerns                                 | {'youthId':{youth},'title':'New','typeOfConcern':'SYSTEM_CONCERN'}",
            "GET    | /api/concerns/{concern}                       |",
            "GET    | /api/concerns/{concern}/updates               |",
            "POST   | /api/concerns/{concern}/updates/youth         | {'youthId':{youth},'updateText':'Hello'}",
            "PUT    | /api/concerns/{concern}                       | {'title':'Changed','typeOfConcern':'SYSTEM_CONCERN'}",
            "PATCH  | /api/concerns/{concern}/cancel                |",
            "DELETE | /api/concerns/{concern}                       |",
            "POST   | /api/events/rsvp                              | {'eventId':{event},'userId':{user}}",
            "GET    | /api/events/rsvp/user/{user}                  |",
            "GET    | /api/notifications/youth/{youth}              |",
            "GET    | /api/notifications/user/{user}                |",
            "GET    | /api/notifications/user/{user}/unread         |",
            "GET    | /api/notifications/user/{user}/unread-count   |",
            "PUT    | /api/notifications/{notification}/read        |",
            "PUT    | /api/notifications/user/{user}/mark-all-read  |" })
    void onlyTheOwnerReachesTheirData(String method, String pathTemplate, String jsonTemplate) throws Exception {
        String path = fill(pathTemplate);
        String json = jsonTemplate == null ? "" : fill(jsonTemplate).replace('\'', '"');

        assertThat(callWithoutLogin(method, path, json).getStatus()).isEqualTo(401);
        assertThat(call(otherYouth.getUserId(), YOUTH, method, path, json).getStatus()).isEqualTo(403);
        // An SK official can have the same ID as a youth
        assertThat(call(owner.getUserId(), SK_OFFICIAL, method, path, json).getStatus()).isEqualTo(403);
        assertThat(call(owner.getUserId(), YOUTH, method, path, json).getStatus()).isBetween(200, 201);
    }

    @ParameterizedTest
    @CsvSource({ "true, 200", "false, 403" })
    void onlyTheOwnerCancelsTheirRsvp(boolean isOwner, int status) throws Exception {
        String json = fill("{\"eventId\":{event},\"userId\":{user}}");
        call(owner.getUserId(), YOUTH, "POST", "/api/events/rsvp", json);

        int callerId = isOwner ? owner.getUserId() : otherYouth.getUserId();
        assertThat(call(callerId, YOUTH, "DELETE", fill("/api/events/{event}/rsvp/{user}"), "").getStatus())
                .isEqualTo(status);
    }

    private String fill(String template) {
        return template
                .replace("{youth}", String.valueOf(owner.getYouthId()))
                .replace("{user}", String.valueOf(owner.getUserId()))
                .replace("{concern}", String.valueOf(concernId))
                .replace("{notification}", String.valueOf(notificationId))
                .replace("{event}", String.valueOf(eventId));
    }

    private User createYouth(String email) {
        YouthProfile profile = new YouthProfile();
        profile.setFirstName("First");
        profile.setLastName("Last");
        profile.setBirthday(LocalDate.of(2005, 1, 1));
        profile.setContactNumber("0917");
        profile.setCompleteAddress("Address");
        profile.setCreatedAt(LocalDateTime.now());

        User user = new User();
        user.setYouthId(youthProfileRepo.saveAndFlush(profile).getYouthId());
        user.setRoleId(YOUTH);
        user.setEmail(email);
        user.setPasswordHash("hash");
        user.setStatus(User.STATUS_APPROVED);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        return userRepo.saveAndFlush(user);
    }
}
