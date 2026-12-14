package rw.cimis.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.admin.domain.SystemSetting;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, String> {
}
