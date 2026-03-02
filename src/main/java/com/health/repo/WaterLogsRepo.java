package com.health.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.pojo.UserProfileData;
import com.health.pojo.WaterLogs;

@Repository
public interface WaterLogsRepo extends JpaRepository<WaterLogs, Long> {

	@Query("SELECT SUM(w.amountMl) FROM WaterLogs w"+
	" WHERE w.userProfile = :profile"+""
    + " AND w.logDate BETWEEN :today AND :endDate")
    Double getTotalWaterForDay(@Param("profile") UserProfileData  profile,
    		                   @Param("today") LocalDate today,
    		                   @Param("endDate") LocalDate endDate)
    ;
	
	@Query("SELECT w FROM WaterLogs w WHERE w.userProfile.user.userEmail = :email AND w.logDate = :today")
	List<WaterLogs> findWaters(@Param("email") String email, @Param("today") LocalDate today,
			@Param("endDate") LocalDate endDate);

	Optional<WaterLogs> findByUserProfile_User_UserEmail(String email);
	List<WaterLogs> findByUserProfile_User_UserEmailAndLogDateBetweenOrderByLogDateAsc(
            String email, LocalDate start, LocalDate end);
	
	@Modifying
    @Transactional
    @Query("DELETE FROM WaterLogs w WHERE w.userProfile = :profile AND w.logDate = :date AND w.amountMl = :amt")
    void deleteSpecificLog(@Param("profile") UserProfileData  profile, 
                           @Param("date") LocalDate date, 
                           @Param("amt") Double amt);
//	@Transactional
//
//    void deleteByUserAndLogDateAndAmount(UserProfileData userProfile, LocalDate logDate, Double amountMl);
}
