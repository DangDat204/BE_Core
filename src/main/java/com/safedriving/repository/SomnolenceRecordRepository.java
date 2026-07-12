package com.safedriving.repository;

import com.safedriving.entity.SomnolenceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SomnolenceRecordRepository extends JpaRepository<SomnolenceRecord, Long> {
}
