package jsl.group.ollama_demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OllamaDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(OllamaDemoApplication.class, args);
	}

}
