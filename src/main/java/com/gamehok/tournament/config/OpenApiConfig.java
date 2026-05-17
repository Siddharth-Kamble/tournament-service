package com.gamehok.tournament.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tournamentOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Gamehok Tournament Service API")
                        .description("""
                                Single-elimination head-to-head tournament backend.
                                
                                **Flow:**
                                1. Create a tournament (`POST /tournaments`)
                                2. Register players or teams
                                3. Generate the bracket (`POST /tournaments/{id}/bracket/generate`)
                                4. Update match details and set winners (`PATCH /matches/{id}/winner`)
                                5. View standings at any time (`GET /tournaments/{id}/standings`)
                                """)
                        .version("1.0.0")
                         );
    }
}
