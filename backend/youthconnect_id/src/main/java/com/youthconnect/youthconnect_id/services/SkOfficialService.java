package com.youthconnect.youthconnect_id.services;

import java.util.List;

import com.youthconnect.youthconnect_id.dto.AdminSkOfficialRequest;
import com.youthconnect.youthconnect_id.models.SkOfficialsUser;

public interface SkOfficialService {

    List<SkOfficialsUser> getAllSkOfficials();
    SkOfficialsUser getSkOfficialById(int adminId);
    SkOfficialsUser createSkOfficial(AdminSkOfficialRequest request);
    SkOfficialsUser updateSkOfficial(int adminId, AdminSkOfficialRequest request);
    void deleteSkOfficial(int adminId);
    SkOfficialsUser deactivateSkOfficial(int adminId);
    SkOfficialsUser activateSkOfficial(int adminId);
}
