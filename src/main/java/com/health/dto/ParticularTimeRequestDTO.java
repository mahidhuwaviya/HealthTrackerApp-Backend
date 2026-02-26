package com.health.dto;

import java.time.LocalDate;

import com.health.pojo.enums.HealthDataType;

public class ParticularTimeRequestDTO {
	
	private HealthDataType type;
	private String period; // "WEEKLY", "MONTHLY", "CUSTOM"
    private LocalDate customStartDate; // Only used if period is CUSTOM
    private LocalDate customEndDate;
	public HealthDataType getType() {
		return type;
	}
	public void setType(HealthDataType type) {
		this.type = type;
	}
	public String getPeriod() {
		return period;
	}
	public void setPeriod(String period) {
		this.period = period;
	}
	public LocalDate getCustomStartDate() {
		return customStartDate;
	}
	public void setCustomStartDate(LocalDate customStartDate) {
		this.customStartDate = customStartDate;
	}
	public LocalDate getCustomEndDate() {
		return customEndDate;
	}
	public void setCustomEndDate(LocalDate customEndDate) {
		this.customEndDate = customEndDate;
	}
	public ParticularTimeRequestDTO(HealthDataType type, String period, LocalDate customStartDate,
			LocalDate customEndDate) {
		super();
		this.type = type;
		this.period = period;
		this.customStartDate = customStartDate;
		this.customEndDate = customEndDate;
	}
    
    
}
