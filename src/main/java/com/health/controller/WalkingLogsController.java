//package com.health.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.health.daoImpl.WalkingLogsDaoImpl;
//
//@RestController
//@RequestMapping("/api/walking")
//public class WalkingLogsController {
//	
//	
//	@Autowired
//    private WalkingLogsDaoImpl walkingLogsDaoImpl;
//
//    @PostMapping("/sync")
//    public ResponseEntity<?> syncWalkingData(@RequestParam Integer steps) {
//    	Authentication auth= SecurityContextHolder.getContext().getAuthentication();
//		
//        return walkingLogsDaoImpl.syncSteps(auth.getName(), steps);
//    }
//
//}
