package com.safedriving.repository;

import com.safedriving.entity.TripProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripProgressRepository extends JpaRepository<TripProgress, String> {
}
