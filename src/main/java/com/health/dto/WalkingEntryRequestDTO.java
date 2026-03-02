package com.health.dto;

public class WalkingEntryRequestDTO {
	private String date; // LocalDate format
	private Integer disCovered; // e.g., 250
    private String unit;
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public Integer getDisCovered() {
		return disCovered;
	}
	public void setDisCovered(Integer disCovered) {
		this.disCovered = disCovered;
	}
	public String getUnit() {
		return unit;
	}
	public void setUnit(String unit) {
		this.unit = unit;
	}
	public WalkingEntryRequestDTO(String date, Integer disCovered, String unit) {
		super();
		this.date = date;
		this.disCovered = disCovered;
		this.unit = unit;
	}
    

}
