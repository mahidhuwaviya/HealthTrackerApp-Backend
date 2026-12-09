package com.health.daoImpl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.health.dto.WaterLogRequestDTO;
import com.health.pojo.UserInfo;
import com.health.pojo.UserProfileData;
import com.health.pojo.WaterLogs;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WaterLogsRepo;

@ExtendWith(MockitoExtension.class)
class WaterLogsDaoImplTest {

	@Mock private UserProfileDataRepo userProfileDataRepo;
	@Mock private WaterLogsRepo wateLogsRepo;
	@InjectMocks private WaterLogsDaoImpl dao;

	private WaterLogs entryOwnedBy(String email) {
		UserInfo user = new UserInfo();
		user.setUserEmail(email);
		UserProfileData profile = new UserProfileData();
		ReflectionTestUtils.setField(profile, "user", user);
		WaterLogs log = new WaterLogs(250.0, profile);
		ReflectionTestUtils.setField(log, "waterLogId", 7L);
		return log;
	}

	private WaterLogRequestDTO deleteRequest(Long id) {
		WaterLogRequestDTO r = new WaterLogRequestDTO();
		r.setWaterLogId(id);
		return r;
	}

	@Test
	void deletesExactlyOneEntryById() throws Exception {
		WaterLogs entry = entryOwnedBy("me@x.com");
		when(wateLogsRepo.findById(7L)).thenReturn(Optional.of(entry));

		dao.deleteWater("me@x.com", deleteRequest(7L));

		verify(wateLogsRepo).delete(entry);
		verify(wateLogsRepo, never()).deleteSpecificLog(any(), any(), any());
	}

	@Test
	void refusesToDeleteSomeoneElsesEntry() {
		when(wateLogsRepo.findById(7L)).thenReturn(Optional.of(entryOwnedBy("other@x.com")));

		assertThrows(SecurityException.class, () -> dao.deleteWater("me@x.com", deleteRequest(7L)));
		verify(wateLogsRepo, never()).delete(any(WaterLogs.class));
	}
}
