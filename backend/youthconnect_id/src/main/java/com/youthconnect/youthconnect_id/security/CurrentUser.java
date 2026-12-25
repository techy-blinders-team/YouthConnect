package com.youthconnect.youthconnect_id.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

/** The account that sent the current request. */
@Component
public class CurrentUser {

    @Autowired
    private HttpServletRequest request;

    /** Null for administrators and youths. */
    public Integer getSkOfficialId() {
        return request.isUserInRole("SK_OFFICIAL") ? (Integer) request.getAttribute("userId") : null;
    }
}
