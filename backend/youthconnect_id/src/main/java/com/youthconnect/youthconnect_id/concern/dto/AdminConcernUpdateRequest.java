package com.youthconnect.youthconnect_id.concern.dto;

import com.youthconnect.youthconnect_id.concern.enums.ConcernStatus;

public class AdminConcernUpdateRequest {
    private String updateText;
    private ConcernStatus status;

    public String getUpdateText() {
        return updateText; 
    }
    public void setUpdateText(String updateText) {
        this.updateText = updateText; 
    }
    public ConcernStatus getStatus() {
        return status; 
    }
    public void setStatus(ConcernStatus status) {
        this.status = status; 
    }
}