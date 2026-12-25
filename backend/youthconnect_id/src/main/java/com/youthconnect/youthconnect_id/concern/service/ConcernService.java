package com.youthconnect.youthconnect_id.concern.service;

import java.util.List;

import com.youthconnect.youthconnect_id.concern.dto.AdminConcernUpdateRequest;
import com.youthconnect.youthconnect_id.concern.dto.ConcernRequest;
import com.youthconnect.youthconnect_id.concern.dto.ConcernResponse;
import com.youthconnect.youthconnect_id.concern.dto.ConcernUpdateRequest;
import com.youthconnect.youthconnect_id.concern.dto.ConcernUpdateResponse;
import com.youthconnect.youthconnect_id.concern.dto.YouthConcernReplyRequest;
import com.youthconnect.youthconnect_id.concern.enums.ConcernStatus;

public interface ConcernService {
    // Youth
    ConcernResponse submitConcern(ConcernRequest request);
    List<ConcernResponse> getOwnConcerns(int youthId);
    ConcernResponse getConcernById(int concernId);
    ConcernResponse editConcern(int concernId, ConcernUpdateRequest request);
    void cancelConcern(int concernId);
    void deleteConcern(int concernId);

    // Admin
    List<ConcernResponse> getAllConcerns();
    ConcernResponse updateConcernStatus(int concernId, ConcernStatus status);
    void addConcernUpdate(int concernId, int skOfficialId, AdminConcernUpdateRequest request);
    List<ConcernUpdateResponse> getConcernUpdates(int concernId);
    ConcernUpdateResponse addYouthReply(int concernId, YouthConcernReplyRequest request);
}