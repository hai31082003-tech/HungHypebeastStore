package fpt.fresher.assignment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HungHypebeastStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(HungHypebeastStoreApplication.class, args);
	}

}
