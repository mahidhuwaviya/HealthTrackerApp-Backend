package com.health.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.pojo.ExerciseEntry;

public interface ExerciseEntryRepo extends JpaRepository<ExerciseEntry, Long> {

	
	@Query("SELECT e FROM ExerciseEntry e " +
		       "WHERE e.workoutSession.userProfile.user.userEmail = :email " +
		       "AND e.workoutSession.logDate BETWEEN :startDate AND :endDate")
		List<ExerciseEntry> findExercisesInRange(
		    @Param("email") String email, 
		    @Param("startDate") LocalDate startDate, 
		    @Param("endDate") LocalDate endDate
		);
}
