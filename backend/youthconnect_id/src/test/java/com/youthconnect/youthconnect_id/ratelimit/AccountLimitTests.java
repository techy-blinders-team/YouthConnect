package com.youthconnect.youthconnect_id.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.youthconnect.youthconnect_id.administrator.model.Administrator;
import com.youthconnect.youthconnect_id.administrator.repository.AdministratorRepo;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AccountLimitTests {

    private static final String YOUTH_LOGIN = "/api/auth/login";
    private static final String ADMIN_LOGIN = "/api/admin/auth/administrator/login";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AdministratorRepo administratorRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private String email;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        email = UUID.randomUUID() + "@test.local";
    }

    @ParameterizedTest
    @ValueSource(strings = { YOUTH_LOGIN, ADMIN_LOGIN, "/api/admin/auth/sk-official/login" })
    void guessingOnePasswordIsStoppedEvenFromManyAddresses(String path) throws Exception {
        for (int i = 0; i < 10; i++) {
            assertThat(send(path, email, "wrong", newAddress())).isEqualTo(401);
        }
        assertThat(send(path, email.toUpperCase(), "wrong", newAddress())).isEqualTo(429);
        assertThat(send(path, "other-" + email, "wrong", newAddress())).isEqualTo(401);
    }

    @Test
    void aMadeUpAddressDoesNotAvoidTheAddressLimit() throws Exception {
        String realAddress = newAddress();
        for (int i = 0; i < 5; i++) {
            assertThat(send(YOUTH_LOGIN, i + email, "wrong", newAddress() + ", " + realAddress)).isEqualTo(401);
        }
        assertThat(send(YOUTH_LOGIN, "last-" + email, "wrong", newAddress() + ", " + realAddress)).isEqualTo(429);
    }

    @Test
    void aSuccessfulLoginClearsTheFailedOnes() throws Exception {
        Administrator administrator = new Administrator();
        administrator.setUsername("admin");
        administrator.setEmail(email);
        administrator.setPasswordHash(passwordEncoder.encode("right"));
        administrator.setActive(true);
        administrator.setCreatedAt(LocalDateTime.now());
        administratorRepo.saveAndFlush(administrator);

        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 9; i++) {
                assertThat(send(ADMIN_LOGIN, email, "wrong", newAddress())).isEqualTo(401);
            }
            assertThat(send(ADMIN_LOGIN, email, "right", newAddress())).isEqualTo(200);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/password-reset/forgot-password", "/api/password-reset/sk-official/forgot-password" })
    void nobodyCanFloodAnInboxWithResetEmails(String path) throws Exception {
        for (int i = 0; i < 3; i++) {
            assertThat(send(path, email, "", newAddress())).isEqualTo(200);
        }
        assertThat(send(path, " " + email.toUpperCase(), "", newAddress())).isEqualTo(429);
        assertThat(send(path, "other-" + email, "", newAddress())).isEqualTo(200);
    }

    private String newAddress() {
        return UUID.randomUUID().toString();
    }

    private int send(String path, String email, String password, String forwardedFor) throws Exception {
        return mockMvc.perform(post(path)
                .header("X-Forwarded-For", forwardedFor)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andReturn().getResponse().getStatus();
    }
}
