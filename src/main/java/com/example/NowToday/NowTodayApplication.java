package com.example.NowToday;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

import com.example.NowToday.security.JwtFilter;

@SpringBootApplication
public class NowTodayApplication {

	public static void main(String[] args) {
		SpringApplication.run(NowTodayApplication.class, args);
	}

	// Registra el JwtFilter solo en /api/*
	@Bean
	public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter jwtFilter) {
		FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>();
		registration.setFilter(jwtFilter);
		registration.addUrlPatterns("/api/*");
		return registration;
	}

}
