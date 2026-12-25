package com.youthconnect.youthconnect_id.auth.service;

import com.youthconnect.youthconnect_id.auth.dto.AdminLoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.AdminLoginResponse;
import com.youthconnect.youthconnect_id.auth.dto.SkOfficialLoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.SkOfficialLoginResponse;

public interface AdminAuthService {
    SkOfficialLoginResponse loginSkOfficial(SkOfficialLoginRequest request);
    AdminLoginResponse loginAdministrator(AdminLoginRequest request);
}