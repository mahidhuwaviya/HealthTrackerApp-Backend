package com.health.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.pojo.UserProfileData;
import com.health.pojo.WalkingLog;

@Repository
public interface WalkingLogsRepo extends JpaRepository<WalkingLog, Long> {
	Optional<WalkingLog> findFirstByUserAndLogDateOrderByIdAsc(UserProfileData user, LocalDate date);
	Optional<WalkingLog> findByUser_User_UserEmail(String UserEmail);
	List<WalkingLog> findByUser_User_UserEmailAndLogDateBetweenOrderByLogDateAsc( String email, LocalDate start, LocalDate end);
}
