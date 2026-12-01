package com.turathna.travel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import com.turathna.travel.mapper.TravelProgramMapperImpl;
import com.turathna.travel.mapper.VisitMapperImpl;

@SpringBootApplication
@Import({TravelProgramMapperImpl.class, VisitMapperImpl.class})
public class VisitTravelServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VisitTravelServiceApplication.class, args);
	}

}
