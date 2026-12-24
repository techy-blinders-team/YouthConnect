package com.youthconnect.youthconnect_id.services;

import java.util.List;

import com.youthconnect.youthconnect_id.dto.AdminYouthProfileUpdateRequest;
import com.youthconnect.youthconnect_id.models.User;
import com.youthconnect.youthconnect_id.models.YouthProfile;

public interface YouthProfileService {

    List<YouthProfile> getAllYouthProfiles();
    YouthProfile getYouthProfileById(int youthId);
    YouthProfile updateYouthProfile(int youthId, AdminYouthProfileUpdateRequest request);
    User deactivateYouthProfile(int youthId);
    void deleteYouthProfile(int youthId);
}
