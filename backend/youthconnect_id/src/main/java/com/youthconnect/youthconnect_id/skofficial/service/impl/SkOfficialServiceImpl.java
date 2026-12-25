package com.youthconnect.youthconnect_id.skofficial.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.skofficial.dto.AdminSkOfficialRequest;
import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.skofficial.service.SkOfficialService;
import com.youthconnect.youthconnect_id.user.model.Role;
import com.youthconnect.youthconnect_id.user.repository.RoleRepo;

@Service
public class SkOfficialServiceImpl implements SkOfficialService {

    @Autowired
    private SkOfficialRepo skOfficialsRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public List<SkOfficialsUser> getAllSkOfficials() {
        return skOfficialsRepo.findAll();
    }

    @Override
    public SkOfficialsUser getSkOfficialById(int adminId) {
        return skOfficialsRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("SK Official not found"));
    }

    @Override
    @Transactional
    public SkOfficialsUser createSkOfficial(AdminSkOfficialRequest request) {
        Role role = roleRepo.findById(request.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));
        SkOfficialsUser official = new SkOfficialsUser();
        official.setFirstName(request.getFirstName());
        official.setLastName(request.getLastName());
        official.setEmail(request.getEmail());
        official.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        official.setRole(role);
        official.setActive(request.isActive());
        official.setCreatedAt(LocalDateTime.now());
        return skOfficialsRepo.save(official);
    }

    @Override
    @Transactional
    public SkOfficialsUser updateSkOfficial(int adminId, AdminSkOfficialRequest request) {
        SkOfficialsUser official = skOfficialsRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("SK Official not found"));
        Role role = roleRepo.findById(request.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));
        official.setFirstName(request.getFirstName());
        official.setLastName(request.getLastName());
        official.setEmail(request.getEmail());
        official.setRole(role);
        official.setActive(request.isActive());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            official.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        return skOfficialsRepo.save(official);
    }

    @Override
    public void deleteSkOfficial(int adminId) {
        SkOfficialsUser official = skOfficialsRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("SK Official not found"));
        skOfficialsRepo.delete(official);
    }

    @Override
    @Transactional
    public SkOfficialsUser deactivateSkOfficial(int adminId) {
        SkOfficialsUser official = skOfficialsRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("SK Official not found"));
        official.setActive(false);
        return skOfficialsRepo.save(official);
    }

    @Override
    @Transactional
    public SkOfficialsUser activateSkOfficial(int adminId) {
        SkOfficialsUser official = skOfficialsRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("SK Official not found"));
        official.setActive(true);
        return skOfficialsRepo.save(official);
    }
}
