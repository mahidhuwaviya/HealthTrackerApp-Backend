package com.health.dto.usda;

public class FoodNutrient {
	@Override
	public String toString() {
		return "FoodNutrient [nutrientName=" + nutrientName + ", value=" + value + ", unitName=" + unitName + "]";
	}
	private String nutrientName;
    private double value;
    private String unitName;
	public String getNutrientName() {
		return nutrientName;
	}
	public void setNutrientName(String nutrientName) {
		this.nutrientName = nutrientName;
	}
	public double getValue() {
		return value;
	}
	public void setValue(double value) {
		this.value = value;
	}
	public String getUnitName() {
		return unitName;
	}
	public void setUnitName(String unitName) {
		this.unitName = unitName;
	}
    
}
