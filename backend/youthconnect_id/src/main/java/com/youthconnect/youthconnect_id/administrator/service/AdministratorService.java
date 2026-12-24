package com.youthconnect.youthconnect_id.administrator.service;

import java.util.List;

import com.youthconnect.youthconnect_id.administrator.dto.AdministratorResponse;

public interface AdministratorService {

    long getAdministratorCount();
    List<AdministratorResponse> getAllAdministrators();
    AdministratorResponse createAdministrator(String username, String email, String password);
    AdministratorResponse updateAdministrator(int administratorId, String username, String email, boolean active,
            String password);
    void deleteAdministrator(int administratorId);
    AdministratorResponse setAdministratorActiveStatus(int administratorId, boolean active);
}
