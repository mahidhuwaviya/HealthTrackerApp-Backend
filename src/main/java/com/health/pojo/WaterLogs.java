package com.health.pojo;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class WaterLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long waterLogId;

    @Column(nullable = false)
    private Double amountMl; // e.g., 250.0
    @Column(nullable = false)
    private LocalDate logDate;
    @Column(nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime logTime;
    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnore
    private UserProfileData userProfile;

    @PrePersist
    protected void onCreate() {
        this.logDate = LocalDate.now();
        this.logTime= LocalDateTime.now();
    }
    
    

	public WaterLogs() {
		super();
		// TODO Auto-generated constructor stub
	}

	


	public WaterLogs(Double amountMl, UserProfileData userProfile) {
		super();
		this.amountMl = amountMl;
		
		this.userProfile = userProfile;
	}



	public Long getWaterLogId() {
		return waterLogId;
	}

	public Double getAmountMl() {
		return amountMl;
	}

	public void setAmountMl(Double amountMl) {
		this.amountMl = amountMl;
	}



	public LocalDate getLogDate() {
		return logDate;
	}



	public UserProfileData getUserProfile() {
		return userProfile;
	}

	public void setUserProfile(UserProfileData userProfile) {
		this.userProfile = userProfile;
	}



	@Override
	public String toString() {
		return "WaterLogs [waterLogId=" + waterLogId + ", amountMl=" + amountMl + ", logDate=" + logDate + ", logTime="
				+ logTime + ", userProfile=" + userProfile + "]";
	}

    
    
}