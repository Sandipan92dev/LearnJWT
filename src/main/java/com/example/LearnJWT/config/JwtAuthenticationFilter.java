package com.example.LearnJWT.config;

//import org.apache.catalina.startup.WebAnnotationSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
//import org.springframework.data.jpa.repository.query.EqlParser.New_valueContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

//import com.example.LearnJWT.model.LoginForm;
import com.example.LearnJWT.service.JwtService;
import com.example.LearnJWT.service.MyUserDetailService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@Configuration
public class JwtAuthenticationFilter extends OncePerRequestFilter{
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	MyUserDetailService myUserDetailService;
	
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,  FilterChain filterChain)  throws ServletException, IOException {
		
		String authHeader = request.getHeader("Authorization");
		if(authHeader == null || !authHeader.startsWith("Bearer")) {
			filterChain.doFilter(request, response);
            return;
		}
		
		String jwt = authHeader.substring(7);
		String username = jwtService.extractUsername(jwt);
		
		if(username!=null && SecurityContextHolder.getContext().getAuthentication()== null )  {
		 UserDetails userDetails =	myUserDetailService.loadUserByUsername(username);
		 
		 	if(userDetails !=null && jwtService.isTokenValid(jwt)) { //check token is valid or not
		 		
//		 		get the LoginForm details form token
		 		UsernamePasswordAuthenticationToken authenticationToken =new UsernamePasswordAuthenticationToken(
		 				username,
		 				userDetails.getPassword(),
		 				userDetails.getAuthorities()
		 				
		 				);
		 		
		 		authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		 		 SecurityContextHolder.getContext().setAuthentication(authenticationToken);
		 	}
		}
		
		 filterChain.doFilter(request, response);
		
	}
}
