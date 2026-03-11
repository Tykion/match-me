package com.kood.match_me;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MatchMeApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatchMeApplication.class, args);
	}

}
