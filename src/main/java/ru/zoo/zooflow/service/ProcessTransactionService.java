package ru.zoo.zooflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.zoo.zooflow.entity.ProcessLog;
import ru.zoo.zooflow.entity.ProcessedSku;
import ru.zoo.zooflow.repository.ProcessLogRepository;
import ru.zoo.zooflow.repository.ProcessedSkuRepository;

@Service
public class ProcessTransactionService {

    private final ProcessLogRepository logRepo;
    private final ProcessedSkuRepository skuRepo;

    public ProcessTransactionService(ProcessLogRepository logRepo, ProcessedSkuRepository skuRepo) {
        this.logRepo = logRepo;
        this.skuRepo = skuRepo;
    }

    /**
     * Атомарное сохранение успешного результата.
     * Если сохранение в skuRepo упадет, лог не запишется (откат).
     */
    @Transactional
    public void saveSuccess(String article) {
        logRepo.save(new ProcessLog(article, ProcessLog.LogStatus.SUCCESS, null));
        skuRepo.save(new ProcessedSku(article));
    }

    /**
     * Сохранение ошибки.
     * Делаем в отдельной транзакции, так как SUCCESS не должен откатываться,
     * если мы ловим ошибку.
     */
    @Transactional
    public void saveError(String article, String errorMessage) {
        logRepo.save(new ProcessLog(article, ProcessLog.LogStatus.ERROR, errorMessage));
    }
}