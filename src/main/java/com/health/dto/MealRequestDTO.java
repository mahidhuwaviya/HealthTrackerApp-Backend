package com.health.dto;

import com.health.pojo.enums.MealType;

public class MealRequestDTO {
	private String foodName;
    private Double quantity;
    private MealType type; // Matches MealType enum
    private String date; // LocalDate format
	@Override
	public String toString() {
		return "MealRequest [foodName=" + foodName + ", quantity=" + quantity + ", type=" + type + ", date=" + date
				+ "]";
	}
	public String getFoodName() {
		return foodName;
	}
	public void setFoodName(String foodName) {
		this.foodName = foodName;
	}
	public Double getQuantity() {
		return quantity;
	}
	public void setQuantity(Double quantity) {
		this.quantity = quantity;
	}
	public MealType getType() {
		return type;
	}
	public void setType(MealType type) {
		this.type = type;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}

}
