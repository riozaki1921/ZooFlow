package ru.zoo.zooflow.integration.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;

@Service
@Profile("test") // Работает только когда запущен профиль "test"
public class MockCriticService implements AiCriticService {
    private static final Logger log = LoggerFactory.getLogger(MockCriticService.class);

    @Override
    public AiGeneratedData validateAndFix(AiGeneratedData originalData) {
        log.info("[MOCK CRITIC] Начинаю проверку карточки: {}", originalData.title());

        // Имитируем задержку "размышления" критика
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        log.info("[MOCK CRITIC] Проверка пройдена. Ошибок не найдено.");

        // Возвращаем данные без изменений (имитируем, что ИИ не нашел ошибок)
        return originalData;
    }
}