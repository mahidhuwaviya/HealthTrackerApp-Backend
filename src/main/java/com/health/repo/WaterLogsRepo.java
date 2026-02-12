package com.health.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.pojo.UserProfileData;
import com.health.pojo.WaterLogs;

@Repository
public interface WaterLogsRepo extends JpaRepository<WaterLogs, Long> {

	@Query("SELECT SUM(w.amountMl) FROM WaterLogs w"+
	" WHERE w.userProfile = :profile"+""
    + " AND w.loggedAt >= :today")
    Double getTotalWaterForDay(@Param("profile") UserProfileData  profile,
    		                   @Param("today") LocalDate today);
	
	@Query("SELECT w FROM WaterLogs w WHERE w.userProfile.user.userEmail = :email AND w.loggedAt = :today")
	List<WaterLogs> findWaters(@Param("email") String email, @Param("today") LocalDate today);

	Optional<WaterLogs> findByUserProfile_User_UserEmail(String email);
}
