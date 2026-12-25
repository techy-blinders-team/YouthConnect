package com.youthconnect.youthconnect_id.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.youthconnect.youthconnect_id.administrator.repository.AdministratorRepo;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;

/** Tells whether the account of a login token may still be used. */
@Component
public class ActiveAccounts {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private SkOfficialRepo skOfficialRepo;

    @Autowired
    private AdministratorRepo administratorRepo;

    /** The email is compared too, so a token never works for another account with the same ID. */
    public boolean isActive(int roleId, int id, String email) {
        return switch (roleId) {
            case 1 -> userRepo.findById(id)
                    .filter(user -> user.isActive() && User.STATUS_APPROVED.equalsIgnoreCase(user.getStatus()))
                    .filter(user -> user.getRoleId() == roleId && email.equalsIgnoreCase(user.getEmail()))
                    .isPresent();
            case 2 -> skOfficialRepo.findById(id)
                    .filter(official -> official.isActive() && email.equalsIgnoreCase(official.getEmail()))
                    .isPresent();
            case 3 -> administratorRepo.findById(id)
                    .filter(admin -> admin.isActive() && email.equalsIgnoreCase(admin.getEmail()))
                    .isPresent();
            default -> false;
        };
    }
}
