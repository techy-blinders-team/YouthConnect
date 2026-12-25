package com.youthconnect.youthconnect_id.youth.service;

import java.util.List;

import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.youth.dto.AdminYouthProfileUpdateRequest;
import com.youthconnect.youthconnect_id.youth.model.YouthProfile;

public interface YouthProfileService {

    List<YouthProfile> getAllYouthProfiles();
    YouthProfile getYouthProfileById(int youthId);
    YouthProfile updateYouthProfile(int youthId, AdminYouthProfileUpdateRequest request);
    User deactivateYouthProfile(int youthId);
    void deleteYouthProfile(int youthId);
}
