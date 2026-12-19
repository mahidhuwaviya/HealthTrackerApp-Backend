package com.health.services;


import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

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
	
	/**
	 * Builds the search URL with each value encoded exactly once. A raw string let
	 * "mac & cheese" split into two parameters, and pre-encoding with URLEncoder got
	 * encoded a second time by RestTemplate.
	 */
	URI searchUri(String query, Integer pageSize) {
		UriComponentsBuilder b = UriComponentsBuilder.fromUriString(apiUrl + "/foods/search")
				.queryParam("api_key", "{key}")
				.queryParam("query", "{query}");
		if (pageSize != null) {
			b.queryParam("pageSize", pageSize);
		}
		return b.encode().buildAndExpand(Map.of("key", apiKey, "query", query == null ? "" : query)).toUri();
	}

	public FoodSearchResponse searchFoodData(String query) {
        return restTemplate.getForObject(searchUri(query, null), FoodSearchResponse.class);
    }

	public List<String> searchFood( String query){
    	try {
    		URI url = searchUri(query, 5);
			FoodSearchResponse response = restTemplate.getForObject(url, FoodSearchResponse.class);
			if(response!=null && response.getFoods()!=null) {
				return response.getFoods().stream()
						.map(FoodItem::getDescription)
						.toList();
			}
			return Collections.emptyList();
		} catch (Exception e) {
			System.err.println("Error calling USDA API: " + e.getMessage());
			return Collections.emptyList();
		}
	}

}

