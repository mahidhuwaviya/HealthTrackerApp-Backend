package com.health.dto;



import org.springframework.transaction.annotation.Transactional;

import com.health.pojo.WalkingLog;

@Transactional(readOnly = true)
public class DashboardDTO {
	
	private MealResponseDTO dailyLog;    // Contains totals and meal list
    private UserProfileDataDTO profile;  // Contains age, height, targets
    private WaterResponseDTO totalWaterToday;
    private WorkoutResponseDTO workoutLog;
    private WalkingResponseDTO walkingStats;
	public MealResponseDTO getDailyLog() {
		return dailyLog;
	}
	public void setDailyLog(MealResponseDTO dailyLog) {
		this.dailyLog = dailyLog;
	}
	public UserProfileDataDTO getProfile() {
		return profile;
	}
	public void setProfile(UserProfileDataDTO profile) {
		this.profile = profile;
	}
	public WaterResponseDTO getTotalWaterToday() {
		return totalWaterToday;
	}
	public void setTotalWaterToday(WaterResponseDTO totalWaterToday) {
		this.totalWaterToday = totalWaterToday;
	}
	public WorkoutResponseDTO getWorkoutLog() {
		return workoutLog;
	}
	public void setWorkoutLog(WorkoutResponseDTO workoutLog) {
		this.workoutLog = workoutLog;
	}
	public WalkingResponseDTO getWalkingStats() {
		return walkingStats;
	}
	public void setWalkingStats(WalkingResponseDTO walkingStats) {
		this.walkingStats = walkingStats;
	}
	public DashboardDTO(MealResponseDTO dailyLog, UserProfileDataDTO profile, WaterResponseDTO totalWaterToday,
			WorkoutResponseDTO workoutLog, WalkingResponseDTO walkingStats) {
		super();
		this.dailyLog = dailyLog;
		this.profile = profile;
		this.totalWaterToday = totalWaterToday;
		this.workoutLog = workoutLog;
		this.walkingStats = walkingStats;
	}
	public DashboardDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "DashboardDTO [dailyLog=" + dailyLog + ", profile=" + profile + ", totalWaterToday=" + totalWaterToday
				+ ", workoutLog=" + workoutLog + ", walkingStats=" + walkingStats + "]";
	}
    
    
  
	

	
    

}
