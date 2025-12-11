package com.example.LearnJWT.config;



import java.util.Arrays;
import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class IpRestrictionConfig {

    @Bean
    public FilterRegistrationBean<IpRestrictionFilter> ipRestrictionFilterRegistrationBean(IpRestrictionFilter ipRestrictionFilter) {
        FilterRegistrationBean<IpRestrictionFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(ipRestrictionFilter);
        registrationBean.addUrlPatterns("/*"); // Protect ALL endpoints
        registrationBean.setOrder(1); // Run after Spring Security filters
        return registrationBean;
    }

    @Bean
    public IpRestrictionFilter ipRestrictionFilterBean() {
        List<String> allowedIps = Arrays.asList("0:0:0:0:0:0:0:1","127.0.0.1","192.168.112.157","43.204.108.93","157.*"); // 0:0:0:0:0:0:0:1 Replace with your actual public IP(s)
//    	List<String> allowedIps = Arrays.asList();
    	return new IpRestrictionFilter(allowedIps);
        
    }
}

