package com.health.dao;



import com.health.dto.UserProfileDataDTO;

public interface UserProfileDataDao {
//	public boolean AddORUpdateUserProfileData(UserProfileData u,String userEmail) throws Exception;

	public boolean AddUserProfileData(UserProfileDataDTO u,String userEmail) throws Exception;
	public boolean UpdateUserProfileData(UserProfileDataDTO u,String userEmail) throws Exception;
	public UserProfileDataDTO GetUserProfileData(String userEmail) throws Exception;


}
