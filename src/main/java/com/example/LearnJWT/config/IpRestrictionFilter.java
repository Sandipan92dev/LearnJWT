package com.example.LearnJWT.config;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus; // This import is crucial

import org.springframework.web.filter.GenericFilterBean;

// print the IP on page
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IpRestrictionFilter extends GenericFilterBean {

    private final List<String> allowedIps;

    public IpRestrictionFilter(List<String> allowedIps) {
        this.allowedIps = allowedIps;
    }
    
    private static final Logger logger = LoggerFactory.getLogger(IpRestrictionFilter.class); // Get a logger instance
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = httpRequest.getRemoteAddr();
        logger.info("Client IP: {}", clientIp);  // Log the IP address
        
        /////// 
        
        boolean isAllowed = false;
        for (String allowedIp : allowedIps) {
            if (allowedIp.endsWith("*")) {
                String prefix = allowedIp.substring(0, allowedIp.length() - 1);
                if (clientIp.startsWith(prefix)) {
                    isAllowed = true;
                    break;
                }
            } else if (allowedIp.equals(clientIp)) {
                isAllowed = true;
                break;
            }
        }
        
        if (!isAllowed) {
            httpResponse.setStatus(HttpStatus.FORBIDDEN.value());
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"message\":\"Access Denied: Unauthorized IP Address\"}");
            return;
        }
       /////// 
//        if (!allowedIps.contains(clientIp)) {
//            httpResponse.setStatus(HttpStatus.FORBIDDEN.value()); // Now this will work
//            httpResponse.setContentType("application/json");
//            httpResponse.getWriter().write("{\"message\":\"Access Denied: Unauthorized IP Address\"}"+clientIp);
//            return;
//        }

        chain.doFilter(request, response);
    }
}