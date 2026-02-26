package com.health.dto;

import java.time.LocalDate;
import java.util.List;

import com.health.pojo.MealEntry;

public class MealResponseDTO {
	 private LocalDate logDate;
	 private Double totalDailyCalories;
	 private Double totalDailyProtein;
	 private Double totalDailyCarbs;
	 private Double totalDailyFats;
	 private List<MealEntry> todaysMeals;
	 public MealResponseDTO(LocalDate logDate, Double totalDailyCalories, Double totalDailyProtein,
			Double totalDailyCarbs, Double totalDailyFats, List<MealEntry> todaysMeals) {
		super();
		this.logDate = logDate;
		this.totalDailyCalories = totalDailyCalories;
		this.totalDailyProtein = totalDailyProtein;
		this.totalDailyCarbs = totalDailyCarbs;
		this.totalDailyFats = totalDailyFats;
		this.todaysMeals = todaysMeals;
	 }
	 public LocalDate getLogDate() {
		 return logDate;
	 }
	 public void setLogDate(LocalDate logDate) {
		 this.logDate = logDate;
	 }
	 public Double getTotalDailyCalories() {
		 return totalDailyCalories;
	 }
	 public void setTotalDailyCalories(Double totalDailyCalories) {
		 this.totalDailyCalories = totalDailyCalories;
	 }
	 public Double getTotalDailyProtein() {
		 return totalDailyProtein;
	 }
	 public void setTotalDailyProtein(Double totalDailyProtein) {
		 this.totalDailyProtein = totalDailyProtein;
	 }
	 public Double getTotalDailyCarbs() {
		 return totalDailyCarbs;
	 }
	 public void setTotalDailyCarbs(Double totalDailyCarbs) {
		 this.totalDailyCarbs = totalDailyCarbs;
	 }
	 public Double getTotalDailyFats() {
		 return totalDailyFats;
	 }
	 public void setTotalDailyFats(Double totalDailyFats) {
		 this.totalDailyFats = totalDailyFats;
	 }
	 public List<MealEntry> getTodaysMeals() {
		 return todaysMeals;
	 }
	 public void setTodaysMeals(List<MealEntry> todaysMeals) {
		 this.todaysMeals = todaysMeals;
	 }
	 @Override
	 public String toString() {
		return "MealResponseDTO [logDate=" + logDate + ", totalDailyCalories=" + totalDailyCalories
				+ ", totalDailyProtein=" + totalDailyProtein + ", totalDailyCarbs=" + totalDailyCarbs
				+ ", totalDailyFats=" + totalDailyFats + ", todaysMeals=" + todaysMeals + "]";
	 }
	 
}
