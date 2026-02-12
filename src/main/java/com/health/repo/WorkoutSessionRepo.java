package com.health.repo;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.pojo.DailyMealLogs;
import com.health.pojo.UserProfileData;
import com.health.pojo.WorkoutSession;

@Repository
public interface WorkoutSessionRepo extends JpaRepository<WorkoutSession, Long> {
	@Query("SELECT SUM(s.totalCaloriesBurned) FROM WorkoutSession s " +
		       "WHERE s.userProfile = :profile " +
		       "AND s.startTime >= :logDate")
		Double getBurnedCaloriesForDay(@Param("profile") UserProfileData profile, 
		                               @Param("startOfDay") LocalDate logDate);
	
	Optional<WorkoutSession> findByUserProfile_User_UserEmail(String email);
//	Optional<WorkoutSession> findByUserProfile_User_UserEmailAndStartTime(String userEmail, LocalDate logDate);
	Optional<WorkoutSession> findByUserProfile_User_UserEmailAndStartTime(String userEmail, LocalDate logDate);

}
