package com.fisec_sse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
public class FisecSseApplication {

	public static void main(String[] args) {
//		System.setProperty("user.timezone", "US");
		java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("US"));
		SpringApplication.run(FisecSseApplication.class, args);
	}

}
