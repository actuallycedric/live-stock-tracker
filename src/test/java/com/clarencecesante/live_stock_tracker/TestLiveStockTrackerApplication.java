package com.clarencecesante.live_stock_tracker;

import org.springframework.boot.SpringApplication;


public class TestLiveStockTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.from(LiveStockTrackerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
