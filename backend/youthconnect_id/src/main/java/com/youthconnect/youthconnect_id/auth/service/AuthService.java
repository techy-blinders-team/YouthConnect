package com.youthconnect.youthconnect_id.auth.service;

import com.youthconnect.youthconnect_id.auth.dto.LoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.LoginResponse;
import com.youthconnect.youthconnect_id.auth.dto.RegistrationRequest;
import com.youthconnect.youthconnect_id.auth.dto.RegistrationResponse;

public interface AuthService {
    RegistrationResponse registerUser(RegistrationRequest request);
    LoginResponse loginUser(LoginRequest request);
}
