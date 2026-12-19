package com.health.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.health.filter.JwtFilter;
import com.health.services.MyUserDetailsServices;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Autowired
    private HttpCookieOAuth2AuthorizationRequestRepository cookieAuthRepo; // This must match the field name you use below
	
	@Value("${app.pepper}")
	private String pepper;
	
	@Autowired
	private MyUserDetailsServices userDetailsService;
	
	@Autowired 
	private JwtFilter jwtFilter;

	@Autowired
	private OAuth2LoginSuccessHandler successHandler;
	
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .exceptionHandling(exception -> exception
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), 
                    new AntPathRequestMatcher("/api/**")
                )
            )
        .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; script-src 'self'; object-src 'none';")
                )
            )
        .authorizeHttpRequests(request -> request
                .requestMatchers(
                        "/api/auth/**",
                        "/api/health",
                        // Spring's error page: without this, any exception thrown by a
                        // controller is re-dispatched here unauthenticated and comes back
                        // as 401, which the frontend treats as "session expired".
                        "/error",
                        "/oauth2/**",
                        "/login/oauth2/**"               
                        )
                .permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated() // Protect all other API data
                .anyRequest().authenticated())
        
        
        .oauth2Login(oauth2 -> oauth2
        	    .authorizationEndpoint(auth -> auth
        	        .authorizationRequestRepository(cookieAuthRepo)
        	    )
        	    .successHandler(successHandler) // This bean handles the ?token= handover
        	)
       
        .sessionManagement(session -> 
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .logout(logout -> logout
            .logoutUrl("/api/logout")
            .deleteCookies("accessToken")
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .addLogoutHandler((request, response, authentication) -> {
                SecurityContextHolder.clearContext();
            })
            .logoutSuccessHandler((request, response, authentication) -> {
            	ResponseCookie cookie = ResponseCookie.from("accessToken", "")
            	        .path("/")
            	        .httpOnly(true)
            	        .secure(true)    // Required for production
            	        .sameSite("None") // MUST match your Login Success Handler
            	        .maxAge(0)        // Deletes the cookie
            	        .build();
            	    
            	    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            	    response.setStatus(HttpServletResponse.SC_OK); })
        )
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
}
    
    @Bean
     PasswordEncoder passwordEncoder() {
//    	return new BCryptPasswordEncoder(); // Standard BCrypt, no pepper
    	BCryptPasswordEncoder delegate = new BCryptPasswordEncoder();        
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return delegate.encode(rawPassword + pepper);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return delegate.matches(rawPassword + pepper, encodedPassword);
            }
        };
    }
    
    @Bean
     AuthenticationProvider authenticationProvider() {
    	DaoAuthenticationProvider provider= new DaoAuthenticationProvider();
    	provider.setUserDetailsService(userDetailsService);
    	provider.setPasswordEncoder( passwordEncoder() );
    	return provider;
    	
    	
    }
    
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    	return config.getAuthenticationManager();
    }
    
    
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5000","https://health-tracker-app-frontend.vercel.app")); // No wildcards!
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowCredentials(true); // Required for sessions/cookies
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "X-Timezone"));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    
    
}