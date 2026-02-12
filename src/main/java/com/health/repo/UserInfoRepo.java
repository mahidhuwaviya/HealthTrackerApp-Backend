package com.health.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.pojo.UserInfo;

@Repository
public interface UserInfoRepo extends JpaRepository<UserInfo, UUID>{
	 Optional<UserInfo> findByUserEmail(String userEmail);
	 Optional<UserInfo> findByUserName(String userName);

}
