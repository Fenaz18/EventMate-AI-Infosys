package com.infosys.eventmate.repository;

import com.infosys.eventmate.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(String status);

    List<Event> findByCreatedBy(String createdBy);

    List<Event> findByCategory(String category);
}