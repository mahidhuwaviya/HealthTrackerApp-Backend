package com.health.dto.usda;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FoodSearchResponse {
	private List<FoodItem> foods;

	public List<FoodItem> getFoods() {
		return foods;
	}

	public void setFoods(List<FoodItem> foods) {
		this.foods = foods;
	}

	@Override
	public String toString() {
		return "FoodSearchResponse [foods=" + foods + "]";
	}
	

}
