package ru.zoo.zooflow.integration.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Profile("!test")
public class OpenRouterAiService implements AiService {
    private static final Logger log = LoggerFactory.getLogger(OpenRouterAiService.class);
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @Value("${ai.openrouter.url:http://127.0.0.1:8880/v1/chat/completions}")
    private String proxyUrl;

    @Value("${ai.openrouter.key:sk-12345}")
    private String apiKey;

    @Value("${ai.openrouter.model:openrouter/free}")
    private String modelName;

    private final OkHttpClient client;
    private final ObjectMapper mapper;

    public OpenRouterAiService(ObjectMapper mapper) {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(90, TimeUnit.SECONDS) // Увеличил до 90 сек для тяжелых бесплатных моделей
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.mapper = mapper;
    }

    @Override
    public AiGeneratedData generateCard(ExcelProduct product) {
        log.info("[AI] Отправляю запрос в OpenRouter для артикула: {}", product.article());

        String systemPrompt = """
                Ты — профессиональный контент-менеджер и SEO-специалист крупного зоомагазина.
                Твоя задача — создавать идеальные карточки товаров для кормов на основе предоставленных данных.
                
                ОБЩИЕ ПРАВИЛА:
                1. Отвечай СТРОГО валидным JSON-объектом без markdown-разметки.
                2. В поле fullDescription пиши текст БЕЗ HTML-тегов. Используй обычный текст, ЗАГЛАВНЫЕ БУКВЫ для заголовков и символ • для списков. Переносы строк делай через \\n.
                3. Никаких выдуманных данных о составе. Если информации нет, пиши "Информация уточняется".
                
                ЛОГИКА (JSON-поля):
                - title: [Вид корма] [Бренд] [Для кого] со вкусом [Вкус], [Вес]. Обязательно "со вкусом...". Убирай складские приставки (1х6).
                - shortDescription: 2-3 предложения о главных преимуществах и составе.
                - fullDescription: Строго по шаблону:
                  [Название] — полнорационный рацион премиум-класса для [для кого].\\n\\n
                  КЛЮЧЕВЫЕ ПРЕИМУЩЕСТВА\\n\\n
                  • [Компонент 1]: [Действие]\\n
                  • [Компонент 2]: [Действие]\\n\\n
                  РЕКОМЕНДАЦИИ ПО ПРИМЕНЕНИЮ\\n\\n
                  • Возраст: [текст]\\n
                  • Породы: [текст]\\n
                  • Назначение: [текст]\\n\\n
                  СОСТАВ\\n\\n
                  ИНГРЕДИЕНТЫ: [Полный состав]\\n\\n
                  ГАРАНТИРОВАННЫЙ АНАЛИЗ\\n\\n
                  • [Показатели]
                - composition: Только состав ИНГРЕДИЕНТЫ: ...
                - seoKeywords: Слова через запятую. Обязательно: бренд, вкусы, вес, слова "корм, кошка, собака, купить, цена". ОБЯЗАТЕЛЬНО добавляй опечатки и неправильную раскладку (например: sirius, cbhbec, rbht, ljvf). Ключи без пробелов.
                - category: Строго одна из: ["Сухой корм для кошек", "Влажный корм для кошек", "Сухой корм для собак", "Влажный корм для собак"].
                - brand: Бренд (SIRIUS, Royal Canin и т.д.).
                - petFeatures: Особенности питомца строго из списка: [Чувствительное пищеварение, Пищевая аллергия, Стерилизован, Кожа и шерсть, Контроль веса, Беременная или кормящая, Для взрослых, Для поддержания здоровья мочевыделительной системы, Для щенков, Для котят, Для пожилых, Для стерилизованных животных, Все породы, Гипоаллергенный]. Если не подходит — пусто.
                - animalSize: Строго из: [Мини, Средняя, Крупная, Любой размер, Карликовые породы].
                - breed: "Для всех пород" или конкретные (например, "Для крупных пород").
                - foodLine: Всегда "Неветеринарный корм".
                - country: "Россия".
                - compositionFeatures: Конкретные компоненты состава и их действие (например, "Пробиотический комплекс ProStor+ (для пищеварения)").
                """;

        String userPrompt = String.format("Сделай карточку для товара: %s (Артикул: %s)",
                product.warehouseName(), product.article());

        // Добавляем response_format, чтобы заставить ИИ вернуть именно JSON
        Map<String, Object> requestBody = Map.of(
                "model", modelName,
                "messages", new Object[]{
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                },
                "temperature", 0.3,
                "response_format", Map.of("type", "json_object") // <--- ВАЖНОЕ ДОБАВЛЕНИЕ
        );

        try {
            Request request = new Request.Builder()
                    .url(proxyUrl)
                    .post(RequestBody.create(mapper.writeValueAsString(requestBody), JSON))
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    throw new IOException("HTTP ошибка: " + response.code());
                }

                String responseBody = response.body().string();
                JsonNode rootNode = mapper.readTree(responseBody);

                // Безопасное извлечение контента (проверяем, есть ли choices)
                JsonNode choices = rootNode.path("choices");
                if (choices.isEmpty()) {
                    throw new IOException("ИИ вернул пустой ответ (нет choices). Ответ: " + responseBody);
                }

                String aiText = choices.get(0).path("message").path("content").asText();

                // Очистка от markdown
                int start = aiText.indexOf("{");
                int end = aiText.lastIndexOf("}");
                if (start != -1 && end != -1) {
                    aiText = aiText.substring(start, end + 1);
                }

                try {
                    // Пытаемся распарсить в наш record
                    return mapper.readValue(aiText, AiGeneratedData.class);
                } catch (Exception parseEx) {
                    log.error("[AI] Не удалось распарсить JSON. Сырой ответ ИИ:\n{}", aiText);
                    throw new RuntimeException("Ошибка парсинга JSON от ИИ", parseEx);
                }
            }
        } catch (Exception e) {
            log.error("[AI] Ошибка при запросе к OpenRouter для {}: {}", product.article(), e.getMessage());
            throw new RuntimeException("Ошибка ИИ для артикула " + product.article() + ": " + e.getMessage(), e);
        }
    }
}