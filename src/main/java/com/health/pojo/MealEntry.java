package com.health.pojo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.health.pojo.enums.MealType;


@Entity
// Postgres doesn't index foreign keys by itself; day totals and deletes look up by this.
@Table(indexes = @Index(name = "idx_meal_entry_daily_log", columnList = "daily_log_id"))
public class MealEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mealEntryId;

    @Column(nullable = false)
    private String foodName;

    @Column(nullable = false)
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fats;
    private Double Quantity;

    @Enumerated(EnumType.STRING)
    private MealType type;

    // The exact time they logged it
    private LocalDateTime logTime;

    @ManyToOne
    @JoinColumn(name = "daily_log_id", nullable = false)
    @JsonIgnore
    private DailyMealLogs dailyLog;

    @PrePersist
    protected void onCreate() {
        this.logTime = LocalDateTime.now();
    }

	public MealEntry() {
		super();
	}


	public MealEntry(Long mealEntryId, String foodName, Double calories, Double protein, Double carbs, Double fats,
			Double quantity, MealType type, DailyMealLogs dailyLog) {
		super();
		this.mealEntryId = mealEntryId;
		this.foodName = foodName;
		this.calories = calories;
		this.protein = protein;
		this.carbs = carbs;
		this.fats = fats;
		this.Quantity = quantity;
		this.type = type;
		
		this.dailyLog = dailyLog;
	}

	public Long getMealEntryId() {
		return mealEntryId;
	}

	public void setMealEntryId(Long mealEntryId) {
		this.mealEntryId = mealEntryId;
	}

	public String getFoodName() {
		return foodName;
	}

	public void setFoodName(String foodName) {
		this.foodName = foodName;
	}

	public Double getCalories() {
		return calories;
	}

	public void setCalories(Double calories) {
		this.calories = calories;
	}

	public Double getProtein() {
		return protein;
	}

	public void setProtein(Double protein) {
		this.protein = protein;
	}

	public Double getCarbs() {
		return carbs;
	}

	public void setCarbs(Double carbs) {
		this.carbs = carbs;
	}

	public Double getFats() {
		return fats;
	}

	public void setFats(Double fats) {
		this.fats = fats;
	}

	public MealType getType() {
		return type;
	}

	public void setType(MealType type) {
		this.type = type;
	}

	
	public LocalDateTime getLogTime() {
		return logTime;
	}

	public DailyMealLogs getDailyLog() {
		return dailyLog;
	}

	public void setDailyLog(DailyMealLogs dailyLog) {
		this.dailyLog = dailyLog;
	}

	public Double getQuantity() {
		return Quantity;
	}

	public void setQuantity(Double quantity) {
		Quantity = quantity;
	}

	@Override
	public String toString() {
		return "MealEntry [mealEntryId=" + mealEntryId + ", foodName=" + foodName + ", calories=" + calories
				+ ", protein=" + protein + ", carbs=" + carbs + ", fats=" + fats + ", Quantity=" + Quantity + ", type="
				+ type + ", logTime=" + logTime + ", dailyLog=" + dailyLog + "]";
	}


}