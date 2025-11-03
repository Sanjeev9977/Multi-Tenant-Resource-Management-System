package com.example.multitenant.repository;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.multitenant.entity.User;

import java.util.List;
import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

	List<User> findByTenantId(String tenantId);

	Optional<User> findByUsernameAndTenantId(String username, String tenantId);

	Optional<User> findByUsername(String username);
	
	long countByTenantId(String tenantId);
}
