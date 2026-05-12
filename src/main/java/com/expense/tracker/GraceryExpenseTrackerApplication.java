package com.expense.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GraceryExpenseTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(GraceryExpenseTrackerApplication.class, args);
	}

}
