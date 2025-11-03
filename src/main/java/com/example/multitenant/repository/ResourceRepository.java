 

package com.example.multitenant.repository;

import com.example.multitenant.entity.Resource;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {

    Page<Resource> findByTenantIdAndDeletedFalse(String tenantId, Pageable pageable);
    
    List<Resource> findByTenantId(String tenantId);
    
    long countByOwnerId(Long ownerId);
    
    long countByTenantId(String tenantId);
}
