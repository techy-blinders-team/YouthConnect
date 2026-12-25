package com.youthconnect.youthconnect_id.administrator.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.administrator.dto.AdministratorResponse;
import com.youthconnect.youthconnect_id.administrator.model.Administrator;
import com.youthconnect.youthconnect_id.administrator.repository.AdministratorRepo;
import com.youthconnect.youthconnect_id.administrator.service.AdministratorService;

@Service
public class AdministratorServiceImpl implements AdministratorService {

    private static final String PASSWORD_POLICY_REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,64}$";

    @Autowired
    private AdministratorRepo administratorRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public long getAdministratorCount() {
        return administratorRepo.count();
    }

    @Override
    public List<AdministratorResponse> getAllAdministrators() {
        return administratorRepo.findAll().stream()
                .map(this::toAdministratorResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AdministratorResponse createAdministrator(String username, String email, String password) {
        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedEmail = email == null ? "" : email.trim();
        String normalizedPassword = password == null ? "" : password.trim();

        if (normalizedUsername.isEmpty() || normalizedEmail.isEmpty() || normalizedPassword.isEmpty()) {
            throw new IllegalArgumentException("Username, email, and password are required.");
        }

        validatePasswordPolicy(normalizedPassword);

        if (administratorRepo.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("Username is already in use.");
        }

        if (administratorRepo.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already in use.");
        }

        Administrator administrator = new Administrator();
        administrator.setUsername(normalizedUsername);
        administrator.setEmail(normalizedEmail);
        administrator.setPasswordHash(passwordEncoder.encode(normalizedPassword));
        administrator.setActive(true);
        administrator.setCreatedAt(LocalDateTime.now());

        Administrator savedAdministrator = administratorRepo.save(administrator);
        return toAdministratorResponse(savedAdministrator);
    }

    @Override
    @Transactional
    public AdministratorResponse updateAdministrator(int administratorId, String username, String email, boolean active,
            String password) {
        Administrator administrator = administratorRepo.findById(administratorId)
                .orElseThrow(() -> new RuntimeException("Administrator not found"));

        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedEmail = email == null ? "" : email.trim();
        String normalizedPassword = password == null ? "" : password.trim();

        administrator.setUsername(normalizedUsername);
        administrator.setEmail(normalizedEmail);
        administrator.setActive(active);

        if (!normalizedPassword.isEmpty()) {
            validatePasswordPolicy(normalizedPassword);
            administrator.setPasswordHash(passwordEncoder.encode(normalizedPassword));
        }

        Administrator savedAdministrator = administratorRepo.save(administrator);
        return toAdministratorResponse(savedAdministrator);
    }

    @Override
    @Transactional
    public void deleteAdministrator(int administratorId) {
        Administrator administrator = administratorRepo.findById(administratorId)
                .orElseThrow(() -> new RuntimeException("Administrator not found"));
        administratorRepo.delete(administrator);
    }

    @Override
    @Transactional
    public AdministratorResponse setAdministratorActiveStatus(int administratorId, boolean active) {
        Administrator administrator = administratorRepo.findById(administratorId)
                .orElseThrow(() -> new RuntimeException("Administrator not found"));
        administrator.setActive(active);
        Administrator savedAdministrator = administratorRepo.save(administrator);
        return toAdministratorResponse(savedAdministrator);
    }

    private AdministratorResponse toAdministratorResponse(Administrator administrator) {
        return new AdministratorResponse(
                administrator.getAdministratorId(),
                administrator.getUsername(),
                administrator.getEmail(),
                administrator.isActive(),
                administrator.getCreatedAt());
    }

    private void validatePasswordPolicy(String password) {
        if (!password.matches(PASSWORD_POLICY_REGEX)) {
            throw new IllegalArgumentException(
                    "Password must be 8-64 characters and include at least 1 uppercase, 1 lowercase, 1 number, and 1 special character.");
        }
    }
}
