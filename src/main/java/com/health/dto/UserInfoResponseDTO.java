package com.health.dto;

public class UserInfoResponseDTO {
	private String userName;
	private String userEmail;
	private String userRole;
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
	public String getUserRole() {
		return userRole;
	}
	public void setUserRole(String userRole) {
		this.userRole = userRole;
	}
	public UserInfoResponseDTO(String userName, String userEmail, String userRole) {
		super();
		this.userName = userName;
		this.userEmail = userEmail;
		this.userRole = userRole;
	}
	
}
