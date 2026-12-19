package com.health.pojo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;

@Entity
// One row per user per day (see db/README.md).
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_daily_meal_logs_profile_day", columnNames = {"profile_id", "log_date"}))
public class DailyMealLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long dailyLogId;

    @Column(nullable = false)
    private LocalDate logDate; // e.g., 2026-01-13

    // Link back to your UserProfileData
    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnore
    private UserProfileData userProfile;

    // Total calories for the whole day (updated as meals are added)
    private Double totalDailyCalories = 0.0;
    private Double totalDailyProtein = 0.0;
    private Double totalDailyCarbs = 0.0;
    private Double totalDailyFats = 0.0;


    @OneToMany(mappedBy = "dailyLog", cascade = CascadeType.ALL,fetch = FetchType.EAGER)
    @JsonIgnore
    private List<MealEntry> mealEntries = new ArrayList<>();

    public void addMealEntry(MealEntry entry) {
        mealEntries.add(entry);
        entry.setDailyLog(this); // Link the child to this parent
        
        // Add to the daily total
        if (entry.getCalories() != null) {
            this.totalDailyCalories += entry.getCalories();
        }
        if (entry.getProtein() != null) {
            this.totalDailyProtein += entry.getProtein();
        }
        if (entry.getCarbs() != null) {
            this.totalDailyCarbs += entry.getCarbs();
        }
        if (entry.getFats() != null) {
            this.totalDailyFats += entry.getFats();
        }
        
    }
    
    

	public DailyMealLogs() {
		super();
	}


	





	public DailyMealLogs(LocalDate logDate, UserProfileData userProfile) {
		super();
		// Use the requested day: the lookup is by this date, so it must match or a
		// second row for the same day gets created and later lookups fail.
		this.logDate = logDate != null ? logDate : LocalDate.now();
		this.userProfile = userProfile;
	}



	public DailyMealLogs(LocalDate logDate, UserProfileData userProfile, Double totalDailyCalories,
			Double totalDailyProtein, Double totalDailyCarbs, Double totalDailyFats, List<MealEntry> mealEntries) {
		super();
		this.logDate = logDate;
		this.userProfile = userProfile;
		this.totalDailyCalories = totalDailyCalories;
		this.totalDailyProtein = totalDailyProtein;
		this.totalDailyCarbs = totalDailyCarbs;
		this.totalDailyFats = totalDailyFats;
		this.mealEntries = mealEntries;
	}



	public Double getTotalDailyCarbs() {
		return totalDailyCarbs;
	}



	public void setTotalDailyCarbs(Double totalDailyCarbs) {
		this.totalDailyCarbs = totalDailyCarbs;
	}



	public Double getTotalDailyFats() {
		return totalDailyFats;
	}



	public void setTotalDailyFats(Double totalDailyFats) {
		this.totalDailyFats = totalDailyFats;
	}





	public Long getDailyLogId() {
		return dailyLogId;
	}


	public LocalDate getLogDate() {
		return logDate;
	}

	public void setLogDate(LocalDate logDate) {
		this.logDate = logDate;
	}

	public UserProfileData getUserProfile() {
		return userProfile;
	}

	public void setUserProfile(UserProfileData userProfile) {
		this.userProfile = userProfile;
	}

	public Double getTotalDailyCalories() {
		return totalDailyCalories;
	}

	public void setTotalDailyCalories(Double totalDailyCalories) {
		this.totalDailyCalories = totalDailyCalories;
	}

	public Double getTotalDailyProtein() {
		return totalDailyProtein;
	}

	public void setTotalDailyProtein(Double totalDailyProtein) {
		this.totalDailyProtein = totalDailyProtein;
	}

	public List<MealEntry> getMealEntries() {
		return mealEntries;
	}

	public void setMealEntries(List<MealEntry> mealEntries) {
		this.mealEntries = mealEntries;
	}

    
    
}