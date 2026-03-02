package com.health.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.pojo.DailyMealLogs;
import com.health.pojo.UserProfileData;

@Repository
public interface DailyMealRepo extends JpaRepository<DailyMealLogs, Long> {
	Optional<DailyMealLogs> findByUserProfile_User_UserEmailAndLogDate(String userEmail, LocalDate logDate);

   
        // Finds all logs between two dates for a specific user
//    List<DailyMealLogs> findByUserProfileAndLogDateBetweenOrderByLogDateAsc(
//            UserProfileData userProfile, 
//            LocalDate startDate, 
//            LocalDate endDate
//    );
//    
//    
//    @Query("SELECT d FROM DailyMealLogs d LEFT JOIN FETCH d.mealEntries WHERE d.userProfile.user.userEmail = :email AND d.logDate = :date")
//    List<DailyMealLogs> findWithMeals(@Param("email") String email, @Param("date") LocalDate date);
////    
//    @Query("SELECT d FROM DailyMealLogs d LEFT JOIN FETCH d.mealEntries " +
//    	       "WHERE d.userProfile.user.userEmail = :email " +
//    	       "AND d.logDate BETWEEN :startDate AND :endDate ORDER BY d.logDate ASC")
////    	List<DailyMealLogs> findWithMealsInRange(@Param("email") String email, 
//    	                                         @Param("startDate") LocalDate start, 
//    	                                         @Param("endDate") LocalDate end);
}

