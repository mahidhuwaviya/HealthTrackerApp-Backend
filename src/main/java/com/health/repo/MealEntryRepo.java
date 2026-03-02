package com.health.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.pojo.MealEntry;
import com.health.pojo.UserProfileData;

public interface MealEntryRepo extends JpaRepository<MealEntry, Long> {
//	@Query("SELECT m FROM MealEntry m " +
//		       "WHERE m.dailyLog.userProfile.user.userEmail = :email " +
//		       "AND m.dailyLog.logDate = :date")
//		List<MealEntry> findMeals(@Param("email") String email, @Param("date") LocalDate date);
	@Query("SELECT m FROM MealEntry m " + 
		       "WHERE m.dailyLog.userProfile = :user " +
		       "AND m.dailyLog.logDate BETWEEN :startDate AND :endDate")
		List<MealEntry> findMealsByDateRange(
		    @Param("user") UserProfileData user, 
		    @Param("startDate") LocalDate startDate, 
		    @Param("endDate") LocalDate endDate
		);
	
	
}
