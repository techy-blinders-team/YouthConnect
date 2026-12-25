package com.youthconnect.youthconnect_id.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import jakarta.servlet.Filter;

/** Calls the API the way a browser does, with the security rules on and an in-memory database. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
abstract class ApiTestSupport {

    static final int YOUTH = 1;
    static final int SK_OFFICIAL = 2;
    static final int ADMIN = 3;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private Filter springSecurityFilterChain;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(springSecurityFilterChain).build();
    }

    /** Calls as an account that must exist and be active. */
    MockHttpServletResponse call(int callerId, int roleId, String method, String path, String json) throws Exception {
        return callWithToken(tokenFor(callerId, roleId), method, path, json);
    }

    String tokenFor(int callerId, int roleId) {
        Map<String, Object> account = jdbcTemplate.queryForMap(switch (roleId) {
            case YOUTH -> "select email, password_hash from tbl_user where user_id = ?";
            case SK_OFFICIAL -> "select email, password_hash from tbl_sk_official where admin_id = ?";
            default -> "select email, password_hash from tbl_administrator where administrator_id = ?";
        }, callerId);
        return jwtUtil.generateToken((String) account.get("email"), callerId, roleId,
                (String) account.get("password_hash"));
    }

    MockHttpServletResponse callWithToken(String token, String method, String path, String json) throws Exception {
        return send(request(HttpMethod.valueOf(method), path).header("Authorization", "Bearer " + token), json);
    }

    MockHttpServletResponse callWithoutLogin(String method, String path, String json) throws Exception {
        return send(request(HttpMethod.valueOf(method), path), json);
    }

    private MockHttpServletResponse send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json)).andReturn().getResponse();
    }
}
