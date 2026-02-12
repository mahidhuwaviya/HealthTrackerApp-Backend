package com.health.pojo;

import jakarta.persistence.*;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class WaterLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long waterLogId;

    @Column(nullable = false)
    private Double amountMl; // e.g., 250.0
    @Column(nullable = false)
    private LocalDate loggedAt;

    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnore
    private UserProfileData userProfile;

    @PrePersist
    protected void onCreate() {
        this.loggedAt = LocalDate.now();
    }
    
    

	public WaterLogs() {
		super();
		// TODO Auto-generated constructor stub
	}

	


	public WaterLogs(Double amountMl, LocalDate loggedAt, UserProfileData userProfile) {
		super();
		this.amountMl = amountMl;
		this.loggedAt = loggedAt;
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

	public LocalDate getLoggedAt() {
		return loggedAt;
	}

	public void setLoggedAt(LocalDate loggedAt) {
		this.loggedAt = loggedAt;
	}

	public UserProfileData getUserProfile() {
		return userProfile;
	}

	public void setUserProfile(UserProfileData userProfile) {
		this.userProfile = userProfile;
	}

	@Override
	public String toString() {
		return "WaterLogs [waterLogId=" + waterLogId + ", amountMl=" + amountMl + ", loggedAt=" + loggedAt
				+ ", userProfile=" + "user" + "]";
	}
    
    
}