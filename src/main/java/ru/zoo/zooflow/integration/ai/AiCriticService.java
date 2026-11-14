package ru.zoo.zooflow.integration.ai;

import ru.zoo.zooflow.domain.AiGeneratedData;

public interface AiCriticService {
    /**
     * Проверяет сгенерированные данные на логические ошибки и галлюцинации.
     * Если находит ошибку — исправляет её.
     * Если данные не подлежат исправлению — выбрасывает исключение.
     */
    AiGeneratedData validateAndFix(AiGeneratedData originalData);
}