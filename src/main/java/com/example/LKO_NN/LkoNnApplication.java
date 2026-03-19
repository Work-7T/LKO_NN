package com.example.LKO_NN;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(
	    scanBasePackages = {
	        "com.example.LKO_NN",
	        "com.example.LKO_NN.controller"
	    }
	)

			
	public class LkoNnApplication extends SpringBootServletInitializer{

	    public static void main(String[] args) {
	        SpringApplication.run(LkoNnApplication.class, args);
	    }
	    
	    @Override
	    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
	        return builder.sources(LkoNnApplication.class);
	    }

	    // 👇 Add this method *inside* the class, below main()Development Authority
	    @Bean
	    CommandLineRunner printControllers(ApplicationContext ctx) {
	        return args -> {
	            System.out.println("---- Controllers loaded ----");
	            Arrays.stream(ctx.getBeanDefinitionNames())
	                  .filter(n -> n.toLowerCase().contains("controller"))
	                  .sorted()
	                  .forEach(System.out::println);
	        };
	    }
	}
 
