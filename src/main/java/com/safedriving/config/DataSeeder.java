package com.safedriving.config;

import com.safedriving.entity.Account;
import com.safedriving.entity.LicenseClass;
import com.safedriving.entity.VehicleType;
import com.safedriving.entity.enums.AccountRole;
import com.safedriving.entity.enums.AccountStatus;
import com.safedriving.repository.AccountRepository;
import com.safedriving.repository.LicenseClassRepository;
import com.safedriving.repository.VehicleTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seed dữ liệu cơ bản khi khởi động (chỉ chạy nếu bảng đang trống) để có dữ liệu
 * demo/test ngay: 1 tài khoản admin, danh mục hạng bằng lái và loại xe.
 * Có thể xoá class này khi không cần seed tự động nữa.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final LicenseClassRepository licenseClassRepository;
    private final VehicleTypeRepository vehicleTypeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdminAccount();
        seedLicenseClasses();
        seedVehicleTypes();
    }

    private void seedAdminAccount() {
        if (accountRepository.existsByUsername("admin")) return;

        Account admin = Account.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(AccountRole.ADMIN)
                .status(AccountStatus.ACTIVE)
                .isDeleted(false)
                .build();
        accountRepository.save(admin);
        System.out.println(">>> Seeded default admin account: username=admin / password=admin123 (đổi ngay sau khi chạy thử)");
    }

    private void seedLicenseClasses() {
        if (licenseClassRepository.count() > 0) return;

        licenseClassRepository.saveAll(java.util.List.of(
                LicenseClass.builder().id((short) 1).code("B1").name("Hạng B1").capacity(9).build(),
                LicenseClass.builder().id((short) 2).code("B2").name("Hạng B2").capacity(9).build(),
                LicenseClass.builder().id((short) 3).code("C").name("Hạng C").capacity(0).build(),
                LicenseClass.builder().id((short) 4).code("D").name("Hạng D").capacity(30).build(),
                LicenseClass.builder().id((short) 5).code("E").name("Hạng E").capacity(45).build()
        ));
    }

    private void seedVehicleTypes() {
        if (vehicleTypeRepository.count() > 0) return;

        vehicleTypeRepository.saveAll(java.util.List.of(
                VehicleType.builder().id((short) 1).code("BUS29").name("Xe khách 29 chỗ").capacity(29).build(),
                VehicleType.builder().id((short) 2).code("BUS45").name("Xe khách 45 chỗ").capacity(45).build(),
                VehicleType.builder().id((short) 3).code("SLEEPER").name("Xe giường nằm").capacity(40).build()
        ));
    }
}
