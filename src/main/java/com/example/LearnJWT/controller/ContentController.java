package com.example.LearnJWT.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.LearnJWT.model.LoginForm;
import com.example.LearnJWT.service.JwtService;
import com.example.LearnJWT.service.MyUserDetailService;
import com.fasterxml.jackson.core.sym.Name;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
//for swagger
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.security.SecuritySchemes;
import io.swagger.v3.oas.annotations.servers.Server;
//import io.swagger.v3.oas.annotations.responses.ApiResponse;
//import io.swagger.v3.oas.annotations.responses.ApiResponses;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
//import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;



//@SecuritySchemes({    // to authorize the API(LOCK icon top)
//    @SecurityScheme(
//        name = "authBearer",
//        in = SecuritySchemeIn.HEADER,
//        type = SecuritySchemeType.HTTP,
//        scheme = "bearer",
//        bearerFormat = "JWT"
//    )
//})
@OpenAPIDefinition(
		
		info = @Info(
					title = "JWT Content Controller",
					description = "APIs for managing content and authentication for JWT",
					summary = "Content Controller is the example of JWT implementation",
					termsOfService = "T&C",
					contact = @Contact(
							
							name ="JWT-TEST",
							email = "sandipanmaji99@gmail.com"
					),
				
					license = @License(
							name = "Your Licence no."
							),
				
				version = "V1"
			),
			
			servers = {
					@Server(
							description = "Dev",
							url = "http://localhost:8080/"
							
							),
					@Server(
							description = "Test",
							url = "http://localhost:8080/"
							
							)
			}	
		
		)


@RestController
//@Tag( name = "Content Controller", description = "APIs for managing content and authentication for JWT") //for swagger

public class ContentController {
	
	
	@Autowired 
	private AuthenticationManager authenticationManager;
	
	 
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private MyUserDetailService myUserDetailService;
	
	 @Operation(summary = "Welcome Home", description = "Returns a welcome message for all users") // for swagger
	 @GetMapping("/home") //@GetMapping("/xxx")
	public String handleWelcome() {
		return "Welcome Home";
	}
	
	 @Operation(summary = "Admin Home", description = "Returns a welcome message for admin users")
	 
	 
	@GetMapping("/admin/home")
	public String handleAdminHome() {
		return "Welcome to Admin home";
	}
	 
	 
	 //@Hidden // used to hide any API(/user/home) from swagger dashboard
	 
	@Operation(summary = "User Home", description = "Returns a welcome message for regular users")
	@GetMapping("/user/home")
	public String handleUserHome() {
		return "Welcome to User home";
	}
	
	
	@Operation(summary = "Authenticate User", description = "Authenticates the user and generates a JWT token")
	@PostMapping("/authenticate")
	public String authenticateGetToken(@RequestBody LoginForm loginForm) {
		Authentication	authentication	= authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
				loginForm.username(), loginForm.password()
				));
		
		if(authentication.isAuthenticated()) {
			return jwtService.generateToken(myUserDetailService.loadUserByUsername(loginForm.username()));
		}else {
			throw new UsernameNotFoundException("Invalid Cred!");
		}
	}
	
}
