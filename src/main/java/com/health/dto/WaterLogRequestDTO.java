package com.health.dto;

public class WaterLogRequestDTO {
    private Long waterLogId; // set when deleting one specific entry
    private String date; // LocalDate format
	private Double amount; // e.g., 250
    private String unit;
	public Long getWaterLogId() {
		return waterLogId;
	}
	public void setWaterLogId(Long waterLogId) {
		this.waterLogId = waterLogId;
	}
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
		return "WaterLogRequestDTO [waterLogId=" + waterLogId + ", date=" + date + ", amount=" + amount + ", unit=" + unit + "]";
	}

}
