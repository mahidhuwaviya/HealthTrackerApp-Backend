package com.health.pojo;

import com.health.pojo.enums.WorkoutType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class WorkoutCategory {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long WorkoutCategryId;
	
	@Enumerated(EnumType.STRING)
	private WorkoutType type;
	
	private Double metValue;
	
	
	
	public Long getWorkoutCategryId() {
		return WorkoutCategryId;
	}


	public WorkoutCategory() {
		super();
		// TODO Auto-generated constructor stub
	}


	public WorkoutCategory(WorkoutType type, Double metValue) {

		this.type = type;
		this.metValue = metValue;
	}


	public WorkoutType getType() {
		return type;
	}

	public void setType(WorkoutType type) {
		this.type = type;
	}

	public Double getMetValue() {
		return metValue;
	}

	public void setMetValue(Double metValue) {
		this.metValue = metValue;
	}



}
