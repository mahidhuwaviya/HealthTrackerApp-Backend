package com.health.daoImpl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.dao.WalkingLogsDao;
import com.health.dto.WalkingEntryRequestDTO;
import com.health.pojo.UserProfileData;
import com.health.pojo.WalkingLog;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WalkingLogsRepo;
import com.health.util.UserClock;

@Service
public class WalkingLogsDaoImpl implements WalkingLogsDao {

	@Autowired
	private UserProfileDataRepo userProfileDataRepo;

	@Autowired
	private WalkingLogsRepo walkingLogsRepo;

	@Override
	@Transactional
	public Boolean syncSteps(String email, WalkingEntryRequestDTO requestData) throws Exception {
        UserProfileData profile = userProfileDataRepo.findByUser_UserEmail(email)
        		.orElseThrow(() -> new IllegalArgumentException("Please complete your profile first"));
        // The client's day (it sends its local date); the server runs in UTC.
        LocalDate logDate = UserClock.loggableDate(requestData.getDate());

        // Find that day's walking log or create a new one
        WalkingLog walkingLog = walkingLogsRepo.findFirstByUserAndLogDateOrderByIdAsc(profile, logDate)
                .orElseGet(WalkingLog::new);

        walkingLog.setUserProfile(profile);
        walkingLog.setLogDate(logDate);

        // Update steps and auto-calculate distance/calories (validates the count)
        walkingLog.updateSteps(requestData.getDisCovered());

        walkingLogsRepo.saveAndFlush(walkingLog);
        return true;
	}

}
