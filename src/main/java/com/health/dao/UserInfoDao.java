package com.health.dao;




import com.health.dto.OtpVerificationRequestDTO;
import com.health.dto.UserInfoRequestDTO;
import com.health.pojo.UserInfo;


public interface UserInfoDao {

	public String createUserAccount(UserInfoRequestDTO u) throws Exception;
	public String checkUserCredentials(UserInfo u) throws Exception;
	public String UserLoginUsingOauth(String userEmail ) throws Exception;
	public UserInfo getUserAccount(String userEmail) throws Exception;
	public Boolean DeleteUserAccount(String userEmail) throws Exception;
	public Boolean UpdateUserName(String userEmail,String userName) throws Exception;
	
	public String UpdateUserEmail(OtpVerificationRequestDTO request,String verificationToken,String userNewEmail) throws Exception;
	public String UpdateUserPassword(OtpVerificationRequestDTO request,String verificationToken) throws Exception;
	
//	public String sendOtpforVerifyNewEmail(OtpVerificationRequestDTO req) throws Exception;
	public String sendOtpforVerifyEmail(OtpVerificationRequestDTO request)throws Exception;
	public String sendOtpforUpdatePassword(OtpVerificationRequestDTO request)throws Exception;
//	public Boolean verifyOtpforNewEmail(OtpVerificationRequestDTO request,String verificationToken)throws Exception;
//	public Boolean verifyOtpforOldEmail(OtpVerificationRequestDTO request,String verificationToken)throws Exception;

//	public Boolean verifyOtptoUpdateEmail(OtpVerificationRequestDTO request,String verificationToken) throws Exception ;

}
