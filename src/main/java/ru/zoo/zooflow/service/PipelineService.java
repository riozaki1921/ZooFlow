package ru.zoo.zooflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;
import ru.zoo.zooflow.domain.ReadyScriptPayload;
import ru.zoo.zooflow.entity.ProcessLog;
import ru.zoo.zooflow.entity.ProcessedSku;
import ru.zoo.zooflow.integration.ai.AiService;
import ru.zoo.zooflow.integration.excel.ExcelService;
import ru.zoo.zooflow.repository.ProcessLogRepository;
import ru.zoo.zooflow.repository.ProcessedSkuRepository;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class PipelineService {
    private static final Logger log = LoggerFactory.getLogger(PipelineService.class);

    // Внедряем все необходимые зависимости
    private final ExcelService excelService;
    private final AiService aiService;
    private final PayloadMapper mapper;
    private final ProcessedSkuRepository skuRepo;
    private final ProcessLogRepository logRepo;
    private final ObjectMapper objectMapper;

    public PipelineService(ExcelService excelService,
                           AiService aiService,
                           PayloadMapper mapper,
                           ProcessedSkuRepository skuRepo,
                           ProcessLogRepository logRepo,
                           ObjectMapper objectMapper) {
        this.excelService = excelService;
        this.aiService = aiService;
        this.mapper = mapper;
        this.skuRepo = skuRepo;
        this.logRepo = logRepo;
        this.objectMapper = objectMapper;
    }

    public void runPipeline(String filePath) {
        log.info("=== СТАРТ КОНВЕЙЕРА ===");
        List<ExcelProduct> products = excelService.readProductsFromExcel(filePath);
        List<ReadyScriptPayload> drafts = new ArrayList<>();

        int successCount = 0;
        int errorCount = 0;
        int skippedCount = 0;

        for (ExcelProduct product : products) {
            // 1. Проверка идемпотентности (защита от дурака)
            // Если артикул уже в базе — пропускаем (экономия токенов ИИ)
            if (skuRepo.existsByArticle(product.article())) {
                log.info("Артикул {} уже обработан ранее. Пропускаем.", product.article());
                skippedCount++;
                continue;
            }

            try {
                // 2. Генерация контента (ИИ)
                AiGeneratedData aiData = aiService.generateCard(product);

                // 3. Сборка Payload (Mapper)
                ReadyScriptPayload payload = mapper.mapToPayload(product, aiData);
                drafts.add(payload);

                // 4. Логируем успех в БД
                logRepo.save(new ProcessLog(product.article(), ProcessLog.LogStatus.SUCCESS, null));
                skuRepo.save(new ProcessedSku(product.article()));
                successCount++;

            } catch (Exception e) {
                log.error("Ошибка при обработке артикула {}: {}", product.article(), e.getMessage());
                logRepo.save(new ProcessLog(product.article(), ProcessLog.LogStatus.ERROR, e.getMessage()));
                errorCount++;
            }
        }

        // 6. Сохраняем всё в файл (Режим DRY_RUN)
        saveToDraftFile(drafts);

        log.info("=== КОНВЕЙЕР ЗАВЕРШЕН ===");
        log.info("Успешно: {} | Ошибок: {} | Пропущено (уже было в БД): {}", successCount, errorCount, skippedCount);
    }

    private void saveToDraftFile(List<ReadyScriptPayload> drafts) {
        try {
            File file = new File("draft_products.json");
            // writerWithDefaultPrettyPrinter делает красивые отступы в JSON
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, drafts);
            log.info("✅ JSON сохранен в файл: {}", file.getAbsolutePath());
        } catch (Exception e) {
            log.error("Не удалось сохранить JSON в файл: {}", e.getMessage());
        }
    }
}