package ru.zoo.zooflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;
import ru.zoo.zooflow.domain.ReadyScriptPayload;
import ru.zoo.zooflow.integration.ai.AiCriticService;
import ru.zoo.zooflow.integration.ai.AiService;
import ru.zoo.zooflow.integration.excel.ExcelService;
import ru.zoo.zooflow.mapper.PayloadMapper;
import ru.zoo.zooflow.repository.ProcessedSkuRepository; // Нужен только для existsByArticle

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class PipelineService {
    private static final Logger log = LoggerFactory.getLogger(PipelineService.class);

    private final ExcelService excelService;
    private final AiService aiService;
    private final AiCriticService aiCriticService;
    private final PayloadMapper mapper;
    private final ProcessedSkuRepository skuRepo; // Оставляем для проверки
    private final ProcessTransactionService txService; // НОВЫЙ СЕРВИС
    private final ObjectMapper objectMapper;

    private static final int MAX_CONCURRENT_AI_REQUESTS = 3;
    private final Semaphore rateLimiter = new Semaphore(MAX_CONCURRENT_AI_REQUESTS);

    public PipelineService(ExcelService excelService,
                           AiService aiService,
                           AiCriticService aiCriticService,
                           PayloadMapper mapper,
                           ProcessedSkuRepository skuRepo,
                           ProcessTransactionService txService,
                           ObjectMapper objectMapper) {
        this.excelService = excelService;
        this.aiService = aiService;
        this.aiCriticService = aiCriticService;
        this.mapper = mapper;
        this.skuRepo = skuRepo;
        this.txService = txService;
        this.objectMapper = objectMapper;
    }
    // пересмотреть конвейер
    public void runPipeline(String filePath) {
        log.info("=== СТАРТ КОНВЕЙЕРА===");
        List<ExcelProduct> products = excelService.readProductsFromExcel(filePath);

        List<ReadyScriptPayload> drafts = Collections.synchronizedList(new ArrayList<>());

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        AtomicInteger skippedCount = new AtomicInteger(0);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            for (ExcelProduct product : products) {
                executor.submit(() -> {
                    if (skuRepo.existsByArticle(product.article())) {
                        log.info("Артикул {} уже обработан. Пропускаем.", product.article());
                        skippedCount.incrementAndGet();
                        return;
                    }

                    try {
                        rateLimiter.acquire();

                        AiGeneratedData aiData;
                        try {
                            // 1. Генерация (Генератор)
                            aiData = aiService.generateCard(product);

                            // 2. Валидация (Критик) <--- НОВЫЙ ШАГ
                            aiData = aiCriticService.validateAndFix(aiData);
                        } finally {
                            rateLimiter.release();
                        }

                        ReadyScriptPayload payload = mapper.mapToPayload(product, aiData);
                        drafts.add(payload);

                        // ВЫЗОВ ТРАНЗАКЦИОННОГО СЕРВИСА
                        txService.saveSuccess(product.article());

                        successCount.incrementAndGet();

                    } catch (Exception e) {
                        log.error("Ошибка при обработке артикула {}: {}", product.article(), e.getMessage());

                        // ВЫЗОВ ТРАНЗАКЦИОННОГО СЕРВИСА ДЛЯ ОШИБКИ
                        txService.saveError(product.article(), e.getMessage());

                        errorCount.incrementAndGet();
                    }
                });
            }

            executor.shutdown();
            if (!executor.awaitTermination(10, TimeUnit.MINUTES)) {
                log.warn("Конвейер не успел завершиться за 10 минут!");
            }
        } catch (InterruptedException e) {
            log.error("Конвейер был прерван: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }

        saveToDraftFile(drafts);

        log.info("=== КОНВЕЙЕР ЗАВЕРШЕН ===");
        log.info("Успешно: {} | Ошибок: {} | Пропущено: {}",
                successCount.get(), errorCount.get(), skippedCount.get());
    }

    private void saveToDraftFile(List<ReadyScriptPayload> drafts) {
        try {
            File file = new File("draft_products.json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, drafts);
            log.info("JSON сохранен в файл: {}", file.getAbsolutePath());
        } catch (Exception e) {
            log.error("Не удалось сохранить JSON в файл: {}", e.getMessage());
        }
    }
}