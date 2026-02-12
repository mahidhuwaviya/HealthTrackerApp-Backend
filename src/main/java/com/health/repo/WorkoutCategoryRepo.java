package com.health.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.pojo.WorkoutCategory;
import com.health.pojo.enums.WorkoutType;

public interface WorkoutCategoryRepo extends JpaRepository<WorkoutCategory, Long> {

	Optional<WorkoutCategory> findByType(WorkoutType type);
	
}
