package com.health.pojo;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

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
	@JsonProperty("password")
	private String userPasswordHash;
	
	@Column(nullable = false, updatable = false)
    private String role = "ROLE_USER";
	
	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	
	
	
	public UserInfo(String userName, String userEmail, String userPasswordHash, String role, LocalDateTime createdAt) {
		super();
		this.userName = userName;
		this.userEmail = userEmail;
		this.userPasswordHash = userPasswordHash;
		this.role = role;
		this.createdAt = createdAt;
	}



	public UserInfo() {
		super();
		// TODO Auto-generated constructor stub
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

	public void setRole(String role) {
		this.role = role;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@Override
	public String toString() {
		return "UserInfo [userId=" + userId + ", userName=" + userName + ", userEmail=" + userEmail
				+ ", userPasswordHash=" + "pass" + ", role=" + role + ", createdAt=" + createdAt + "]";
	}
	


	
	

	
}
