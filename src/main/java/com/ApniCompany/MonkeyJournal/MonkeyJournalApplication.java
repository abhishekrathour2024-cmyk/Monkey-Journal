package com.ApniCompany.MonkeyJournal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class MonkeyJournalApplication {

	public static void main(String[] args) {
		SpringApplication.run(MonkeyJournalApplication.class, args);
	}

}
