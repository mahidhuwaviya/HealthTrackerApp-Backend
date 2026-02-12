package com.health.services;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.health.dto.usda.FoodItem;
import com.health.dto.usda.FoodSearchResponse;

import io.jsonwebtoken.lang.Collections;

@Service
public class FoodApiService {
	

	@Autowired
	private RestTemplate restTemplate;
	
	@Value("${usda.api.key}")
	private String apiKey;
	
	@Value("${usda.api.url}")
	private String apiUrl;
	
	public FoodSearchResponse searchFoodData(String query) {
        String url = String.format("%s/foods/search?api_key=%s&query=%s", 
        		apiUrl, apiKey, query);
        return restTemplate.getForObject(url, FoodSearchResponse.class);
    }

	public List<String> searchFood( String query){
		String encodedTopic = URLEncoder.encode(query, StandardCharsets.UTF_8);

    	String url= String.format("%s/foods/search?query=%s&pageSize=5&api_key=%s", apiUrl, encodedTopic, apiKey);
    	
    	try {
			FoodSearchResponse response = restTemplate.getForObject(url, FoodSearchResponse.class);
			if(response!=null && response.getFoods()!=null) {
				return response.getFoods().stream()
						.map(FoodItem::getDescription)
						.toList();
			}
			return Collections.emptyList();
		} catch (Exception e) {
			System.err.println("Error calling Edamam API: " + e.getMessage());
			return Collections.emptyList();
		}
	}

}

