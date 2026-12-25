package com.youthconnect.youthconnect_id.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.youthconnect.youthconnect_id.concern.repository.ConcernRepo;
import com.youthconnect.youthconnect_id.notification.repository.NotificationRepo;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Tells whether the caller is the youth who owns something. Used as {@code @access} in
 * {@code @PreAuthorize}.
 *
 * The role is always checked too, because youths and SK officials are numbered separately and the
 * same ID can belong to one of each.
 */
@Component("access")
public class AccessRules {

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ConcernRepo concernRepo;

    @Autowired
    private NotificationRepo notificationRepo;

    public boolean isUser(int userId) {
        return request.isUserInRole("USER") && Integer.valueOf(userId).equals(request.getAttribute("userId"));
    }

    public boolean isYouth(int youthId) {
        return userRepo.findByYouthId(youthId).filter(user -> isUser(user.getUserId())).isPresent();
    }

    /** False for a concern that does not exist, so nobody can find out which IDs are in use. */
    public boolean ownsConcern(int concernId) {
        return concernRepo.findById(concernId).filter(concern -> isYouth(concern.getYouthId())).isPresent();
    }

    /** False for a notification that does not exist, so nobody can find out which IDs are in use. */
    public boolean ownsNotification(int notificationId) {
        return notificationRepo.findById(notificationId)
                .filter(notification -> isUser(notification.getUserId())).isPresent();
    }
}
