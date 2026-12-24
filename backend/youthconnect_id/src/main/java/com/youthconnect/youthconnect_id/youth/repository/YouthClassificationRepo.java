package com.youthconnect.youthconnect_id.youth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.youthconnect.youthconnect_id.youth.model.YouthClassification;

@Repository
public interface YouthClassificationRepo extends JpaRepository<YouthClassification, Integer> {
}
