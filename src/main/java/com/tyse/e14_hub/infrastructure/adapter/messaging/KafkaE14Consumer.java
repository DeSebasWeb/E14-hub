package com.tyse.e14_hub.infrastructure.adapter.messaging;

import com.tyse.e14_hub.application.port.input.RegisterE14UseCase;
import com.tyse.e14_hub.domain.model.DivipolCode;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class KafkaE14Consumer {

    private static final Logger logger = Logger.getLogger(KafkaE14Consumer.class.getName());

    private final RegisterE14UseCase registerE14UseCase;

    public KafkaE14Consumer(RegisterE14UseCase registerE14UseCase) {
        this.registerE14UseCase = registerE14UseCase;
    }

    @SuppressWarnings("unchecked")
    @KafkaListener(topics = "${e14hub.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onE14Processed(Map<String, Object> event) {
        try {
            String partido = (String) event.get("partido");

            if (partido != null) {
                processPartidoEvent(event, partido);
            } else {
                processRegularEvent(event);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error processing Kafka event: " + event, e);
        }
    }

    @SuppressWarnings("unchecked")
    private void processRegularEvent(Map<String, Object> event) {
        String e14Name = (String) event.get("e14Name");
        var divipolMap = (Map<String, String>) event.get("divipol");

        if (e14Name == null || divipolMap == null) {
            logger.warning(() -> "Invalid regular event, missing e14Name or divipol: " + event);
            return;
        }

        var divipol = buildDivipolCode(divipolMap);
        registerE14UseCase.registerE14(e14Name, divipol);
    }

    @SuppressWarnings("unchecked")
    private void processPartidoEvent(Map<String, Object> event, String partido) {
        String archivo = (String) event.get("archivo");
        String tipo = (String) event.get("tipo");
        var divipolMap = (Map<String, String>) event.get("divipol");

        if (archivo == null || tipo == null || divipolMap == null) {
            logger.warning(() -> "Invalid partido event, missing archivo, tipo or divipol: " + event);
            return;
        }

        var divipol = buildDivipolCode(divipolMap);
        registerE14UseCase.registerPartidoE14(partido, archivo, tipo, divipol);
    }

    private static DivipolCode buildDivipolCode(Map<String, String> divipolMap) {
        return new DivipolCode(
                divipolMap.getOrDefault("codigoDepartamento", "00"),
                divipolMap.getOrDefault("codigoMunicipio", "000"),
                divipolMap.getOrDefault("zona", ""),
                divipolMap.getOrDefault("puesto", ""),
                divipolMap.getOrDefault("mesa", "")
        );
    }
}
