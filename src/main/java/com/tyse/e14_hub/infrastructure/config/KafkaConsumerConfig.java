package com.tyse.e14_hub.infrastructure.config;

import com.tyse.e14_hub.application.port.input.CoberturaPartidoQueryPort;
import com.tyse.e14_hub.application.port.input.CoberturaQueryPort;
import com.tyse.e14_hub.application.port.input.RegisterE14UseCase;
import com.tyse.e14_hub.application.port.output.CoberturaPartidoReadPort;
import com.tyse.e14_hub.application.port.output.CoberturaReadPort;
import com.tyse.e14_hub.application.port.output.E14ResultadoPersistencePort;
import com.tyse.e14_hub.application.service.CoberturaPartidoQueryService;
import com.tyse.e14_hub.application.service.CoberturaQueryService;
import com.tyse.e14_hub.application.service.RegisterE14Service;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public RegisterE14UseCase registerE14UseCase(E14ResultadoPersistencePort persistence) {
        return new RegisterE14Service(persistence);
    }

    @Bean
    public CoberturaQueryPort coberturaQueryPort(CoberturaReadPort readPort) {
        return new CoberturaQueryService(readPort);
    }

    @Bean
    public CoberturaPartidoQueryPort coberturaPartidoQueryPort(CoberturaPartidoReadPort readPort) {
        return new CoberturaPartidoQueryService(readPort);
    }
}
