package com.health.daoImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.health.dto.UserProfileDataDTO;
import com.health.dto.usda.FoodNutrient;
import com.health.pojo.DailyMealLogs;
import com.health.pojo.UserProfileData;
import com.health.pojo.WalkingLog;
import com.health.pojo.WorkoutSession;
import com.health.util.UserClock;

class ReviewFixesTest {

	private static FoodNutrient nutrient(String name, double value, String unit) {
		FoodNutrient n = new FoodNutrient();
		n.setNutrientName(name);
		n.setValue(value);
		n.setUnitName(unit);
		return n;
	}

	@Test
	void energyUsesKcalNotKj() {
		List<FoodNutrient> nutrients = List.of(nutrient("Energy", 1046, "kJ"), nutrient("Energy", 250, "KCAL"));
		assertEquals(250.0, MealsDaoImpl.getNutrientValue(nutrients, "Energy"));
	}

	@Test
	void mealLogKeepsRequestedDate() {
		LocalDate day = LocalDate.of(2026, 1, 13);
		assertEquals(day, new DailyMealLogs(day, null).getLogDate());
	}

	@Test
	void workoutSessionKeepsRequestedDate() {
		LocalDate day = LocalDate.of(2026, 1, 13);
		assertEquals(day, new WorkoutSession(day, null).getLogDate());
	}

	@Test
	void stepsMustBeSensible() {
		WalkingLog log = new WalkingLog();
		assertThrows(IllegalArgumentException.class, () -> log.updateSteps(-5));
		assertThrows(IllegalArgumentException.class, () -> log.updateSteps(null));
		log.updateSteps(1000);
		assertEquals(1000, log.getSteps());
	}

	@Test
	void profileWeightIsNotConvertedTwice() {
		// The client already sends kg; "lbs" is only how the user wants it shown.
		UserProfileData p = new UserProfileData();
		p.setCurrentWeightKg(80.0);
		p.setTargetWeightKg(70.0);
		p.setWeightUnit("lbs");
		p.setCurrentHeightCm(200.0);
		p.processHealthData();
		assertEquals(80.0, p.getCurrentWeightKg());
		assertEquals(70.0, p.getTargetWeightKg());
		assertEquals("lbs", p.getWeightUnit());
		assertEquals(20.0, p.getBmi(), 1e-9);
	}

	@Test
	void profileRangesAreChecked() {
		UserProfileDataDTO dto = new UserProfileDataDTO();
		assertThrows(IllegalArgumentException.class, () -> UserProfileDataDaoImpl.validate(dto));
		dto.setAge(30);
		dto.setCurrentHeightCm(0.0);
		dto.setCurrentWeightKg(70.0);
		assertThrows(IllegalArgumentException.class, () -> UserProfileDataDaoImpl.validate(dto));
		dto.setCurrentHeightCm(175.0);
		UserProfileDataDaoImpl.validate(dto);
		dto.setCurrentWeightKg(-1.0);
		assertThrows(IllegalArgumentException.class, () -> UserProfileDataDaoImpl.validate(dto));
	}

	@Test
	void clientDateIsUsedWhenSent() {
		assertEquals(LocalDate.of(2026, 3, 1), UserClock.dateOrToday("2026-03-01"));
		assertThrows(IllegalArgumentException.class, () -> UserClock.dateOrToday("not-a-date"));
	}
}
