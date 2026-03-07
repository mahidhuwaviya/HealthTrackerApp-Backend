package com.health.dao;




import com.health.dto.OtpVerificationRequestDTO;
import com.health.dto.UserInfoRequestDTO;
import com.health.pojo.UserInfo;


public interface UserInfoDao {

	public String createUserAccount(UserInfoRequestDTO u) throws Exception;
	public String checkUserCredentials(UserInfo u) throws Exception;
	public String UserLoginUsingOauth(String userEmail ) throws Exception;
	public UserInfo getUserAccount(String userEmail) throws Exception;
	
	public String UpdateUserPassword(OtpVerificationRequestDTO request,String verificationToken) throws Exception;
	
	public String sendOtpforVerifyEmail(OtpVerificationRequestDTO request)throws Exception;
	public String sendOtpforUpdatePassword(OtpVerificationRequestDTO request)throws Exception;
	public Boolean verifyOtptoUpdatePassword(OtpVerificationRequestDTO request,String verificationToken)throws Exception;
}
