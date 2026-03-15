package com.health.dto;

public class UserInfoRequestDTO {
	private String userEmail;
	private String userName;
	private String password;
	private String role;
	
	
	public UserInfoRequestDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public UserInfoRequestDTO(String userEmail, String password) {
		super();
		this.userEmail = userEmail;
		this.password = password;
	}

	public UserInfoRequestDTO(String userEmail, String userName, String password) {
		super();
		this.userEmail = userEmail;
		this.userName = userName;
		this.password = password;
	}

	@Override
	public String toString() {
		return "UserInfoRequestDTO [userEmail=" + userEmail + ", userName=" + userName + ", password=" + password
				+ ", role=" + role + "]";
	}
	
}
