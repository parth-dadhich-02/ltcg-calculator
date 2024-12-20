package com.mutualFund.ltcg_calculator;

import com.mutualFund.ltcg_calculator.models.Zerodha.Quarter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.event.EventListener;
import org.springframework.retry.annotation.EnableRetry;


@SpringBootApplication(scanBasePackages = "com.mutualFund")
@EnableRetry
public class LtcgCalculatorApplication {


	public static void main(String[] args) {
		SpringApplication.run(LtcgCalculatorApplication.class, args);
	}



}
