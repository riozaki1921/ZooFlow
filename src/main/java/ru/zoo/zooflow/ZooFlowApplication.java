package ru.zoo.zooflow;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.zoo.zooflow.service.AiService;
import ru.zoo.zooflow.service.ExcelService;

@SpringBootApplication
public class ZooFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZooFlowApplication.class, args);
    }

    @Bean
    public CommandLineRunner testExcelAndAi(ExcelService excelService, AiService aiService) {
        return args -> {
            System.out.println("--- ЗАПУСК КОНВЕЙЕРА ---");
            var products = excelService.readProductsFromExcel("сириус.xlsx");

            if (!products.isEmpty()) {
                // Берем первый товар
                var firstProduct = products.get(0);

                // Отправляем в ИИ
                var aiData = aiService.generateCard(firstProduct);

                System.out.println("--- РЕЗУЛЬТАТ РАБОТЫ ИИ ---");
                System.out.println("Сгенерированный заголовок: " + aiData.title());
                System.out.println("Ключевые слова: " + aiData.seoKeywords());
                System.out.println("Описание: \n" + aiData.fullDescription());
            }
            System.out.println("--------------------------");
        };
    }
}