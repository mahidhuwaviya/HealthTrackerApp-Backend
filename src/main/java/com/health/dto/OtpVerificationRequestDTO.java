package com.health.dto;

public record OtpVerificationRequestDTO(String email, 
	    String otp, 
//	    String verificationToken, 
	    String newPassword) {

	
	public String email() {
		return email;
	}

	    public String otp() {
		return otp;
	}

//	    public String verificationToken() {
//		return verificationToken;
//	}

	    public String newPassword() {
		return newPassword;
	}
	    

	@Override
	public String toString() {
		return "OtpVerificationRequestDTO [email=" + email + ", otp=" + otp + ", verificationToken=" //+ verificationToken
				+ ", newPassword=" + newPassword + "]";
	}

}
