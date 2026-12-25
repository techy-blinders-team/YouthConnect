package com.youthconnect.youthconnect_id.security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.youthconnect.youthconnect_id.administrator.model.Administrator;
import com.youthconnect.youthconnect_id.administrator.repository.AdministratorRepo;
import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;

/** Finds the accounts that login tokens may still be used for. */
@Component
public class ActiveAccounts {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private SkOfficialRepo skOfficialRepo;

    @Autowired
    private AdministratorRepo administratorRepo;

    /**
     * Empty when the account may not be used. The email is compared too, so a token never works for
     * another account with the same ID.
     */
    public Optional<String> findPasswordHash(int roleId, int id, String email) {
        return switch (roleId) {
            case 1 -> userRepo.findById(id)
                    .filter(user -> user.isActive() && User.STATUS_APPROVED.equalsIgnoreCase(user.getStatus()))
                    .filter(user -> user.getRoleId() == roleId && email.equalsIgnoreCase(user.getEmail()))
                    .map(User::getPasswordHash);
            case 2 -> skOfficialRepo.findById(id)
                    .filter(official -> official.isActive() && email.equalsIgnoreCase(official.getEmail()))
                    .map(SkOfficialsUser::getPasswordHash);
            case 3 -> administratorRepo.findById(id)
                    .filter(admin -> admin.isActive() && email.equalsIgnoreCase(admin.getEmail()))
                    .map(Administrator::getPasswordHash);
            default -> Optional.empty();
        };
    }
}
