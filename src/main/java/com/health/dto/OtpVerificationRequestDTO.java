package com.health.dto;

import com.health.pojo.enums.getOtpType;

public class OtpVerificationRequestDTO {

	private String email;
	private String otp;
	private getOtpType val;
	private String password;
	
	public String getPassword() {
		return password;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getOtp() {
		return otp;
	}
	public void setOtp(String otp) {
		this.otp = otp;
	}
	public getOtpType getVal() {
		return val;
	}
	public void setVal(getOtpType val) {
		this.val = val;
	}
	public OtpVerificationRequestDTO(String email, String otp, getOtpType val) {
		super();
		this.email = email;
		this.otp = otp;
		this.val = val;
	}
	@Override
	public String toString() {
		return "OtpVerificationRequestDTO [email=" + email + ", otp=" + otp + ", val=" + val + ", password=" + password
				+ "]";
	}
   

	

}

