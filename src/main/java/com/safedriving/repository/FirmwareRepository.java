package com.safedriving.repository;

import com.safedriving.entity.Firmware;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FirmwareRepository extends JpaRepository<Firmware, Integer> {
}
