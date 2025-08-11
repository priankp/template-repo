package com.stripe.interview;

import com.google.common.html.HtmlEscapers;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

//@EnableJpaAuditing
//@SpringBootApplication
public class Main {
	public static void main(String... args) {
//		SpringApplication.run(Main.class, args);
		System.out.println("Hello world!");
	}

	public static String useGuavaForSomeReason(String input) {
		return HtmlEscapers.htmlEscaper().escape(input);
	}
}
/*



*/