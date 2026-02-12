package com.health.repo;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.pojo.UserProfileData;

@Repository
public interface UserProfileDataRepo extends JpaRepository<UserProfileData, Long> {
	Optional<UserProfileData> findByUser_UserEmail(String email);
}
