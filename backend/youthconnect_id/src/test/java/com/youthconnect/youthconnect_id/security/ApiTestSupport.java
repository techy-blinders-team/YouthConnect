package com.youthconnect.youthconnect_id.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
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

    private MockMvc mockMvc;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(springSecurityFilterChain).build();
    }

    MockHttpServletResponse call(int callerId, int roleId, String method, String path, String json) throws Exception {
        return send(request(HttpMethod.valueOf(method), path).header("Authorization",
                "Bearer " + jwtUtil.generateToken("caller@test.local", callerId, roleId)), json);
    }

    MockHttpServletResponse callWithoutLogin(String method, String path, String json) throws Exception {
        return send(request(HttpMethod.valueOf(method), path), json);
    }

    private MockHttpServletResponse send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json)).andReturn().getResponse();
    }
}
