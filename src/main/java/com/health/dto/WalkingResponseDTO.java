package com.health.dto;

import java.time.LocalDate;
import java.util.List;

import com.health.pojo.WalkingLog;

public class WalkingResponseDTO {
	List<WalkingLog> list;

	public List<WalkingLog> getList() {
		return list;
	}

	public void setList(List<WalkingLog> list) {
		this.list = list;
		if(list!=null) {
			for( WalkingLog li:list) {
				li.setUserProfile(null);
			}
		}
	}

	public WalkingResponseDTO(List<WalkingLog> list) {
		super();
		this.list = list;
		if(list!=null) {
			for( WalkingLog li:list) {
				li.setUserProfile(null);
			}
		}
		
	}

	@Override
	public String toString() {
		return "WalkingResponseDTO [list=" + list + "]";
	}
		
	    
}
