package com.youthconnect.youthconnect_id.auth.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.youthconnect.youthconnect_id.administrator.model.Administrator;
import com.youthconnect.youthconnect_id.administrator.repository.AdministratorRepo;
import com.youthconnect.youthconnect_id.auth.dto.AdminLoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.AdminLoginResponse;
import com.youthconnect.youthconnect_id.auth.dto.SkOfficialLoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.SkOfficialLoginResponse;
import com.youthconnect.youthconnect_id.auth.service.AdminAuthService;
import com.youthconnect.youthconnect_id.security.JwtUtil;
import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;

@Service
public class AdminAuthServiceImpl implements AdminAuthService {

    @Autowired
    private SkOfficialRepo skOfficialsRepo;

    @Autowired
    private AdministratorRepo administratorRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public SkOfficialLoginResponse loginSkOfficial(SkOfficialLoginRequest request) {
        Optional<SkOfficialsUser> officialOptional = skOfficialsRepo.findByEmail(request.getEmail());

        if (officialOptional.isEmpty()) {
            return new SkOfficialLoginResponse(false, "Invalid email or password");
        }

        SkOfficialsUser official = officialOptional.get();

        if (!passwordEncoder.matches(request.getPassword(), official.getPasswordHash())) {
            return new SkOfficialLoginResponse(false, "Invalid email or password");
        }

        if (!official.isActive()) {
            return new SkOfficialLoginResponse(false, "Account is inactive. Please contact administrator.");
        }

        String token = jwtUtil.generateToken(
            official.getEmail(),
            official.getAdminId(),
            official.getRole().getRoleId(),
            official.getPasswordHash()
        );

        SkOfficialLoginResponse response = new SkOfficialLoginResponse(true, "Login successful");
        response.setToken(token);
        response.setAdminId(official.getAdminId());
        response.setEmail(official.getEmail());
        response.setFirstName(official.getFirstName());
        response.setLastName(official.getLastName());
        response.setRoleId(official.getRole().getRoleId());

        return response;
    }

    @Override
    public AdminLoginResponse loginAdministrator(AdminLoginRequest request) {
        Optional<Administrator> adminOptional = administratorRepo.findByEmail(request.getEmail());

        if (adminOptional.isEmpty()) {
            return new AdminLoginResponse(false, "Invalid email or password");
        }

        Administrator admin = adminOptional.get();

        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            return new AdminLoginResponse(false, "Invalid email or password");
        }

        if (!admin.isActive()) {
            return new AdminLoginResponse(false, "Account is inactive.");
        }

        String token = jwtUtil.generateToken(
            admin.getEmail(),
            admin.getAdministratorId(),
            3,
            admin.getPasswordHash()
        );

        AdminLoginResponse response = new AdminLoginResponse(true, "Login successful");
        response.setToken(token);
        response.setAdministratorId(admin.getAdministratorId());
        response.setEmail(admin.getEmail());
        response.setUsername(admin.getUsername());

        return response;
    }
}