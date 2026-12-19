package com.health.pojo;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
// Postgres doesn't index foreign keys by itself.
@Table(indexes = @Index(name = "idx_weight_entry_profile", columnList = "profile_id"))
public class WeightEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double weightKg;
    private LocalDate logDate;

    @ManyToOne
    @JoinColumn(name = "profile_id")
    @JsonIgnore
    private UserProfileData userProfile;

    @PrePersist
    protected void onCreate() {
        this.logDate = LocalDate.now();
    }
    

	public WeightEntry(Double weightKg, LocalDate logDate, UserProfileData userProfile) {
		super();
		this.weightKg = weightKg;
		this.logDate = logDate;
		this.userProfile = userProfile;
	}



	public WeightEntry() {
		super();
	}


	public Long getId() {
		return id;
	}


	public Double getWeightKg() {
		return weightKg;
	}

	public void setWeightKg(Double weightKg) {
		this.weightKg = weightKg;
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
}