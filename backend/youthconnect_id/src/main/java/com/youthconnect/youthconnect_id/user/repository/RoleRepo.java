package com.youthconnect.youthconnect_id.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.youthconnect.youthconnect_id.user.model.Role;

@Repository
public interface RoleRepo extends JpaRepository<Role, Integer> {
}