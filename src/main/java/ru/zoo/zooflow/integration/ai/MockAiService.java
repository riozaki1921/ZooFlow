package ru.zoo.zooflow.integration.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;

@Service
@Primary
public class MockAiService implements AiService {
    private static final Logger log = LoggerFactory.getLogger(MockAiService.class);

    @Override
    public AiGeneratedData generateCard(ExcelProduct product) {
        log.info("[MOCK AI] Генерирую карточку для артикула: {}", product.article());

        // Имитируем задержку, чтобы было похоже на реальный запрос к нейросети
        try { Thread.sleep(500); } catch (InterruptedException e) {}

        // Формируем фейковый, но красивый ответ
        String fakeTitle = product.warehouseName() + " — идеальный выбор";

        String fakeDescription = """
                <p><strong>%s</strong> — это сбалансированный рацион премиум-класса.</p>
                <h3>Ключевые преимущества</h3>
                <ul>
                    <li>Поддерживает иммунитет</li>
                    <li>Здоровая шерсть и кожа</li>
                </ul>
                """.formatted(product.warehouseName());

        String fakeComposition = "Ингредиенты: мясо птицы, рис, кукуруза, витамины и минералы.";

        // Генерируем ключевые слова из названия
        String[] words = product.warehouseName().split(" ");
        String fakeKeywords = String.join(", ", words) + ", купить, цена, зоомагазин";

        return new AiGeneratedData(
                fakeTitle,
                "Краткое описание для " + product.warehouseName(),
                fakeDescription,
                fakeComposition,
                fakeKeywords,
                "Сухой корм для кошек",
                "SIRIUS"
        );
    }
}