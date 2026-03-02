package com.health.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.pojo.UserProfileData;
import com.health.pojo.WorkoutSession;

@Repository
public interface WorkoutSessionRepo extends JpaRepository<WorkoutSession, Long> {
	@Query("SELECT SUM(s.totalCaloriesBurned) FROM WorkoutSession s " +
		       "WHERE s.userProfile = :profile " +
		       "AND s.logDate BETWEEN :startOfDay AND :endOfDay")
		Double getBurnedCaloriesForDay(@Param("profile") UserProfileData profile, 
		                               @Param("startOfDay") LocalDate startOfDay,
		                               @Param ("endOfDay") LocalDate endOfDay);
	
	Optional<WorkoutSession> findByUserProfile_User_UserEmail(String email);
	Optional<WorkoutSession> findByUserProfile_User_UserEmailAndLogDate(String userEmail, LocalDate logDate);
//	List<WorkoutSession> findByUserProfile_User_UserEmailAndLogDateBetweenOrderByLogDateAsc(String userEmail, LocalDate startOfDay, LocalDate endOfDay);

}
