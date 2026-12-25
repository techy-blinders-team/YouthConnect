package com.youthconnect.youthconnect_id.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletResponse;

import com.youthconnect.youthconnect_id.administrator.model.Administrator;
import com.youthconnect.youthconnect_id.administrator.repository.AdministratorRepo;
import com.youthconnect.youthconnect_id.concern.model.Concern;
import com.youthconnect.youthconnect_id.concern.enums.ConcernStatus;
import com.youthconnect.youthconnect_id.concern.enums.ConcernType;
import com.youthconnect.youthconnect_id.concern.repository.ConcernRepo;
import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;

class ApiAccessTests extends ApiTestSupport {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private SkOfficialRepo skOfficialRepo;

    @Autowired
    private AdministratorRepo administratorRepo;

    @Autowired
    private ConcernRepo concernRepo;

    private User youth;
    private SkOfficialsUser official;
    private Administrator administrator;
    private Map<Integer, Integer> callerIds;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setYouthId(1);
        user.setRoleId(YOUTH);
        user.setEmail("youth@test.local");
        user.setPasswordHash("secret-hash");
        user.setResetToken("secret-token");
        user.setResetTokenExpiry(LocalDateTime.now());
        user.setCreatedAt(LocalDateTime.now());
        youth = userRepo.saveAndFlush(user);

        User youthCaller = new User();
        youthCaller.setYouthId(2);
        youthCaller.setRoleId(YOUTH);
        youthCaller.setEmail("youth-caller@test.local");
        youthCaller.setPasswordHash("hash");
        youthCaller.setStatus(User.STATUS_APPROVED);
        youthCaller.setActive(true);
        youthCaller.setCreatedAt(LocalDateTime.now());
        userRepo.saveAndFlush(youthCaller);

        official = new SkOfficialsUser();
        official.setEmail("official@test.local");
        official.setPasswordHash("hash");
        official.setActive(true);
        skOfficialRepo.saveAndFlush(official);

        administrator = new Administrator();
        administrator.setUsername("admin");
        // The same email as the SK official, which must not mix them up
        administrator.setEmail("official@test.local");
        administrator.setPasswordHash("hash");
        administrator.setCreatedAt(LocalDateTime.now());
        administratorRepo.saveAndFlush(administrator);

        callerIds = Map.of(YOUTH, youthCaller.getUserId(), SK_OFFICIAL, official.getAdminId(),
                ADMIN, administrator.getAdministratorId());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/administrator/backup",
            "POST, /api/administrator/backup/restore",
            "GET, /api/administrator/system-control/status",
            "GET, /api/administrator/administrators",
            "POST, /api/administrator/administrators",
            "DELETE, /api/administrator/administrators/1",
            "POST, /api/administrator/sk-officials",
            "PUT, /api/administrator/sk-officials/1",
            "DELETE, /api/administrator/sk-officials/1",
            "DELETE, /api/administrator/users/1",
            "DELETE, /api/administrator/youth-profiles/1",
            "DELETE, /api/administrator/events/1" })
    void skOfficialCannotUseAdministratorOnlyEndpoints(String method, String path) throws Exception {
        assertThat(call(SK_OFFICIAL, method, path, "{}").getStatus()).isEqualTo(403);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/administrator/users",
            "GET, /api/administrator/youth-profiles",
            "GET, /api/administrator/sk-officials",
            "PUT, /api/administrator/users/999",
            "PUT, /api/administrator/users/999/reactivate",
            "PUT, /api/administrator/youth-profiles/999",
            "PUT, /api/administrator/youth-profiles/999/deactivate" })
    void skOfficialPortalKeepsItsEndpoints(String method, String path) throws Exception {
        assertThat(call(SK_OFFICIAL, method, path, "{}").getStatus()).isNotEqualTo(403);
        assertThat(call(YOUTH, method, path, "{}").getStatus()).isEqualTo(403);
    }

    @Test
    void youthCanListEventsButNotCreateThem() throws Exception {
        String event = "{\"title\":\"Event\",\"description\":\"Text\",\"location\":\"Hall\",\"createdByAdminId\":1,\"eventDate\":\"2027-01-01T10:00:00\"}";

        assertThat(call(YOUTH, "GET", "/api/sk/events", "").getStatus()).isEqualTo(200);
        assertThat(call(YOUTH, "POST", "/api/sk/events", event).getStatus()).isEqualTo(403);
        assertThat(call(SK_OFFICIAL, "POST", "/api/sk/events", event).getStatus()).isEqualTo(201);
    }

    @Test
    void administratorKeepsFullAccess() throws Exception {
        assertThat(call(ADMIN, "GET", "/api/administrator/administrators", "").getStatus()).isEqualTo(200);
        assertThat(call(ADMIN, "GET", "/api/administrator/system-control/status", "").getStatus()).isEqualTo(200);
    }

    @Test
    void onlyAdministratorCanChangeRole() throws Exception {
        String path = "/api/administrator/users/" + youth.getUserId();

        assertThat(call(SK_OFFICIAL, "PUT", path, "{\"roleId\":3}").getStatus()).isEqualTo(403);
        assertThat(youth.getRoleId()).isEqualTo(YOUTH);
        assertThat(call(SK_OFFICIAL, "PUT", path, "{\"roleId\":1,\"status\":\"pending\"}").getStatus()).isEqualTo(200);
        assertThat(call(ADMIN, "PUT", path, "{\"roleId\":2}").getStatus()).isEqualTo(200);
    }

    @Test
    void approvalRecordsTheSkOfficialWhoIsLoggedIn() throws Exception {
        String path = "/api/admin/users/" + youth.getUserId() + "/approve";

        assertThat(call(ADMIN, "POST", path, "{}").getStatus()).isEqualTo(200);
        assertThat(youth.getStatus()).isEqualTo(User.STATUS_APPROVED);
        assertThat(youth.getApprovedBy()).isNull();

        assertThat(call(SK_OFFICIAL, "POST", path, "{\"adminId\":999}").getStatus()).isEqualTo(200);
        assertThat(youth.getApprovedBy()).isEqualTo(callerIds.get(SK_OFFICIAL));
    }

    @Test
    void theAuthorIsTheSkOfficialWhoIsLoggedIn() throws Exception {
        Concern concern = new Concern();
        concern.setYouthId(1);
        concern.setTypeOfConcern(ConcernType.COMMUNITY_CONCERN);
        concern.setTitle("Title");
        concern.setStatus(ConcernStatus.OPEN);
        concern.setCreatedAt(LocalDateTime.now());
        String updates = "/api/admin/concerns/" + concernRepo.saveAndFlush(concern).getConcernId() + "/updates";
        String update = "{\"adminId\":999,\"updateText\":\"Hello\"}";
        String task = "{\"adminId\":999,\"tasking\":\"Task\"}";
        String event = "{\"title\":\"Event\",\"description\":\"Text\",\"location\":\"Hall\",\"createdByAdminId\":999,\"eventDate\":\"2027-01-01T10:00:00\"}";
        int officialId = callerIds.get(SK_OFFICIAL);

        assertThat(call(SK_OFFICIAL, "POST", updates, update).getStatus()).isEqualTo(201);
        assertThat(call(SK_OFFICIAL, "GET", updates, "").getContentAsString())
                .contains("\"updatedByAdminId\":" + officialId);
        assertThat(call(SK_OFFICIAL, "POST", "/api/sk/tasks", task).getContentAsString())
                .contains("\"adminId\":" + officialId);
        assertThat(call(SK_OFFICIAL, "POST", "/api/sk/events", event).getContentAsString())
                .contains("\"createdByAdminId\":" + officialId);

        // Administrators have no SK official ID to sign with
        assertThat(call(ADMIN, "POST", updates, update).getStatus()).isEqualTo(403);
        assertThat(call(ADMIN, "POST", "/api/sk/tasks", task).getStatus()).isEqualTo(403);
        assertThat(call(ADMIN, "POST", "/api/sk/events", event).getContentAsString())
                .contains("\"createdByAdminId\":null");
    }

    @Test
    void aDeactivatedAccountLosesAccessAtOnce() throws Exception {
        String events = "/api/sk/events";
        User youthCaller = userRepo.findById(callerIds.get(YOUTH)).orElseThrow();
        for (int roleId : new int[] { YOUTH, SK_OFFICIAL, ADMIN }) {
            assertThat(call(roleId, "GET", events, "").getStatus()).isEqualTo(200);
        }

        youthCaller.setActive(false);
        official.setActive(false);
        administrator.setActive(false);
        userRepo.flush();
        for (int roleId : new int[] { YOUTH, SK_OFFICIAL, ADMIN }) {
            assertThat(call(roleId, "GET", events, "").getStatus()).isEqualTo(401);
        }
    }

    @Test
    void aNewPasswordEndsEarlierLogins() throws Exception {
        String events = "/api/sk/events";
        User youthCaller = userRepo.findById(callerIds.get(YOUTH)).orElseThrow();
        youthCaller.setResetToken("youth-reset");
        youthCaller.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        official.setResetToken("official-reset");
        official.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepo.flush();
        String youthToken = tokenFor(callerIds.get(YOUTH), YOUTH);
        String officialToken = tokenFor(callerIds.get(SK_OFFICIAL), SK_OFFICIAL);
        String adminToken = tokenFor(callerIds.get(ADMIN), ADMIN);
        assertThat(callWithToken(youthToken, "GET", events, "").getStatus()).isEqualTo(200);

        assertThat(callWithoutLogin("POST", "/api/password-reset/reset-password",
                "{\"token\":\"youth-reset\",\"newPassword\":\"NewPassw0rd!\"}").getStatus()).isEqualTo(200);
        userRepo.flush();
        assertThat(callWithToken(youthToken, "GET", events, "").getStatus()).isEqualTo(401);
        assertThat(callWithToken(officialToken, "GET", events, "").getStatus()).isEqualTo(200);

        assertThat(callWithoutLogin("POST", "/api/password-reset/sk-official/reset-password",
                "{\"token\":\"official-reset\",\"newPassword\":\"NewPassw0rd!\"}").getStatus()).isEqualTo(200);
        administrator.setPasswordHash("new-hash");
        userRepo.flush();
        assertThat(callWithToken(officialToken, "GET", events, "").getStatus()).isEqualTo(401);
        assertThat(callWithToken(adminToken, "GET", events, "").getStatus()).isEqualTo(401);

        // Logging in again works
        for (int roleId : new int[] { YOUTH, SK_OFFICIAL, ADMIN }) {
            assertThat(call(roleId, "GET", events, "").getStatus()).isEqualTo(200);
        }
    }

    @Test
    void aTokenDoesNotWorkForAnotherAccountWithTheSameId() throws Exception {
        String token = jwtUtil.generateToken("someone-else@test.local", official.getAdminId(), SK_OFFICIAL,
                official.getPasswordHash());

        assertThat(callWithToken(token, "GET", "/api/sk/events", "").getStatus()).isEqualTo(401);
    }

    @Test
    void responsesHideCredentials() throws Exception {
        SkOfficialsUser official = new SkOfficialsUser();
        official.setEmail("sk@test.local");
        official.setPasswordHash("secret-hash");
        official.setResetToken("secret-token");
        skOfficialRepo.saveAndFlush(official);

        for (String path : new String[] { "/api/administrator/users", "/api/administrator/sk-officials" }) {
            assertThat(call(ADMIN, "GET", path, "").getContentAsString())
                    .contains("@test.local")
                    .doesNotContain("passwordHash", "resetToken", "secret-");
        }
    }

    private MockHttpServletResponse call(int roleId, String method, String path, String json) throws Exception {
        return call(callerIds.get(roleId), roleId, method, path, json);
    }
}
