package com.health.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExerciseApiServices {
	@Value("${api.exercise.key}")
	private String apiKey;
	
	@Value("${api.exercise.host}")
	private String apiHost;
	
	@Value("${api.exercise.url}")
	private String apiUrl;
	
	@Autowired
	RestTemplate restTemplate=new RestTemplate();
	
	public List<Object> searchExercises(String name){
	
		
		HttpHeaders headers = new HttpHeaders();
		headers.set("X-RapidAPI-Key", apiKey);
		headers.set("X-RapidAPI-Host", apiHost);
		
		HttpEntity<String>entity= new HttpEntity<String>(headers);
		
		
		String url= apiUrl+ "/{name}?limit={limit}";
		Map<String, String> uriVariables = new HashMap<>();
	    uriVariables.put("name", name);
	    uriVariables.put("limit", "10");
		ResponseEntity<List<Object>> response= restTemplate.exchange(url, HttpMethod.GET,entity,
				new ParameterizedTypeReference<List<Object>>() {},uriVariables);
	
		return response.getBody();
		
	}
	

}
