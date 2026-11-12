package ru.zoo.zooflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.zoo.zooflow.service.PipelineService;

@SpringBootApplication
public class ZooFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZooFlowApplication.class, args);
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public CommandLineRunner startPipeline(PipelineService pipelineService) {
        return args -> {
            // Укажи путь к файлу, если он лежит не в корне
            pipelineService.runPipeline("сириус.xlsx");
        };
    }
}