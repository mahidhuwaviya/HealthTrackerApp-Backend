package com.health.dto.usda;

import java.util.List;

public class FoodItem {
	
	@Override
	public String toString() {
		return "FoodItem [description=" + description + ", foodNutrients=" + foodNutrients + "]";
	}
	private String description;
	private List<FoodNutrient> foodNutrients;
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public List<FoodNutrient> getFoodNutrients() {
		return foodNutrients;
	}
	public void setFoodNutrients(List<FoodNutrient> foodNutrients) {
		this.foodNutrients = foodNutrients;
	}
	
}
