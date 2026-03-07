package com.health.dao;




import com.health.dto.OtpVerificationRequestDTO;
import com.health.pojo.UserInfo;


public interface UserInfoDao {

	public String createUserAccount(UserInfo u) throws Exception;
	public String checkUserCredentials(UserInfo u) throws Exception;
	public String UserLoginUsingOauth(String userEmail ) throws Exception;
	public UserInfo getUserAccount(String userEmail) throws Exception;
	
	public String UpdateUserPassword(OtpVerificationRequestDTO request,String verificationToken) throws Exception;
	
	public String sendOtp(String userEmailToSendOtp)throws Exception;
	public Boolean verifyOtptoUpdatePassword(OtpVerificationRequestDTO request,String verificationToken)throws Exception;
}
