package com.health.dto;

public class WaterLogRequestDTO {
    private String date; // LocalDate format
	private Double amount; // e.g., 250
    private String unit;
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public String getUnit() {
		return unit;
	}
	public void setUnit(String unit) {
		this.unit = unit;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	@Override
	public String toString() {
		return "WaterLogRequestDTO [date=" + date + ", amount=" + amount + ", unit=" + unit + "]";
	}

}
