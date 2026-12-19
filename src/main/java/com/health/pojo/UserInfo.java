package com.health.pojo;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;

@Entity
public class UserInfo {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID )
	private UUID userId;
	
	@Column(nullable = false,length = 100,unique = true)
	private String userName;
	
	@Column(nullable = false,unique = true, length = 150)
	@JsonProperty("email")
	private String userEmail;
	
	@Column(nullable = false,length = 255)
	// Read from login requests, never written to a response.
	@JsonProperty(value = "password", access = JsonProperty.Access.WRITE_ONLY)
	private String userPasswordHash;
	
	@Column(nullable = false, updatable = false)
    private String role = "ROLE_USER";
	
	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;
	@OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private UserProfileData profile;
	

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

	
	public UserInfo(String userName, String userEmail, String userPasswordHash) {
		super();
		this.userName = userName;
		this.userEmail = userEmail;
		this.userPasswordHash = userPasswordHash;
	}
	public UserInfo(String userName, String userEmail) {
		super();
		this.userName = userName;
		this.userEmail = userEmail;
//		this.userPasswordHash = userPasswordHash;
	}



	public UserInfo() {
		super();
	}



	public UUID getUserId() {
		return userId;
	}

	

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public String getUserPasswordHash() {
		return userPasswordHash;
	}

	public void setUserPasswordHash(String userPasswordHash) {
		this.userPasswordHash = userPasswordHash;
	}

	public String getRole() {
		return role;
	}



	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	

	@Override
	public String toString() {
		return "UserInfo [userId=" + userId + ", userName=" + userName + ", userEmail=" + userEmail
				+ ", userPasswordHash=" + userPasswordHash + ", role=" + role + ", createdAt=" + createdAt + "]";
	}
	


	
	

	
}
