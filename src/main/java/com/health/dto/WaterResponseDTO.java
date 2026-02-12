package com.health.dto;

import java.util.List;

import com.health.pojo.WaterLogs;

public class WaterResponseDTO {

	private Double TotalamountMl;
	private List<WaterLogs> waterTotal;
	public Double getTotalamountMl() {
		return TotalamountMl;
	}
	public void setTotalamountMl(Double totalamountMl) {
		TotalamountMl = totalamountMl;
	}
	public List<WaterLogs> getWaterTotal() {
		return waterTotal;
	}
	public void setWaterTotal(List<WaterLogs> waterTotal) {
		this.waterTotal = waterTotal;
	}
	
	
	public WaterResponseDTO(Double totalamountMl, List<WaterLogs> waterTotal) {
		super();
		TotalamountMl = totalamountMl;
		this.waterTotal = waterTotal;
	}
	@Override
	public String toString() {
		return "WaterResponseDTO [TotalamountMl=" + TotalamountMl + ", waterTotal=" + waterTotal + "]";
	}

	
}
