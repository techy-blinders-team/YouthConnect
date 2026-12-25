package com.youthconnect.youthconnect_id.event.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.youthconnect.youthconnect_id.event.model.Event;

@Repository
public interface EventRepo extends JpaRepository<Event, Integer> {
}