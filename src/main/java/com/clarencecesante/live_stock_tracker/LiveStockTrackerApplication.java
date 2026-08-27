package com.clarencecesante.live_stock_tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;

import javax.sql.DataSource;

@SpringBootApplication
@EnableScheduling
public class LiveStockTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LiveStockTrackerApplication.class, args);
	}

    @Bean
    public WebMvcConfigurer corsConfig(){

        // spring mvc will scan for any WebMvcConfigurer methods so this will run on startup
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry){
                registry.addMapping("/**").allowedOrigins("*").allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS");;
            }
        };

    }

}

