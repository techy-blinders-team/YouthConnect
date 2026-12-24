package com.youthconnect.youthconnect_id.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;

import jakarta.servlet.Filter;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ApiAccessTests {

    private static final int YOUTH = 1;
    private static final int SK_OFFICIAL = 2;
    private static final int ADMIN = 3;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private Filter springSecurityFilterChain;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private SkOfficialRepo skOfficialRepo;

    private MockMvc mockMvc;
    private User youth;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(springSecurityFilterChain).build();

        User user = new User();
        user.setYouthId(1);
        user.setRoleId(YOUTH);
        user.setEmail("youth@test.local");
        user.setPasswordHash("secret-hash");
        user.setResetToken("secret-token");
        user.setResetTokenExpiry(LocalDateTime.now());
        user.setCreatedAt(LocalDateTime.now());
        youth = userRepo.saveAndFlush(user);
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
        return mockMvc.perform(request(HttpMethod.valueOf(method), path)
                .header("Authorization", "Bearer " + jwtUtil.generateToken("caller@test.local", 1, roleId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andReturn().getResponse();
    }
}
