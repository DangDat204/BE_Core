package com.safedriving.repository;

import com.safedriving.entity.LicenseClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LicenseClassRepository extends JpaRepository<LicenseClass, Short> {
}
