package com.ina.transaction.repository;

import com.ina.transaction.entity.AuditDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditDetailsRepository extends JpaRepository<AuditDetails, UUID> {

}
