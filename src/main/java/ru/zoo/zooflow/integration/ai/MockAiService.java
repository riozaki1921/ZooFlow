package ru.zoo.zooflow.integration.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;

@Service
@Profile("test") // Этот класс используется только если запустить приложение с профилем "test"
public class MockAiService implements AiService {
    private static final Logger log = LoggerFactory.getLogger(MockAiService.class);

    @Override
    public AiGeneratedData generateCard(ExcelProduct product) {
        log.info("[MOCK AI] Генерирую карточку по шаблону для: {}", product.article());

        // 1. Название и краткое описание
        String title = "Сухой корм SIRIUS для стерилизованных кошек со вкусом индейки и курицы, 1,5 кг";
        String shortDesc = "Сухой корм SIRIUS с индейкой и курицей для стерилизованных кошек, 1,5 кг — полнорационный корм премиум-класса для ежедневного питания.";

        // 2. Полное описание (строго в текстовом формате, как в твоем промпте)
        String fullDescription = """
                Сухой корм SIRIUS для стерилизованных кошек с индейкой и курицей, 1,5 кг — полнорационный рацион премиум-класса для повседневного кормления стерилизованных и кастрированных кошек.

                КЛЮЧЕВЫЕ ПРЕИМУЩЕСТВА

                • Для стерилизованных кошек: специальная формула с пониженным содержанием жиров для контроля веса.
                • Мясные ингредиенты: дегидрированное мясо курицы и индейки — источники полноценного белка.
                • Поддержка пищеварения: пробиотический комплекс ProStor+.
                • Омега-3 и Омега-6: для здоровья кожи и шерсти.
                • Таурин: для поддержки сердца и зрения.

                РЕКОМЕНДАЦИИ ПО ПРИМЕНЕНИЮ

                • Возраст: взрослые кошки от 1 года.
                • Породы: все породы.
                • Назначение: повседневное кормление.
                • Норма кормления: определяйте по таблице производителя на упаковке с учётом веса и активности.
                • Переход на новый корм: осуществляйте постепенно в течение 10–14 дней.
                • Подача: корм готов к употреблению.
                • Питьевой режим: обеспечьте постоянный доступ к свежей питьевой воде.

                СОСТАВ

                ИНГРЕДИЕНТЫ: Дегидрированное мясо (курица — 18%, индейка — 12%), кукуруза, пшеница, жир куриный, гидролизованные мясные белки, пробиотический комплекс ProStor+, клюква, сельдерей, юкка Шидигера, метионин, таурин.

                ГАРАНТИРОВАННЫЙ АНАЛИЗ

                • Сырой протеин — 30%
                • Сырой жир — 12%
                • Сырая клетчатка — 3,5%
                • Сырая зола — 6,2%
                • Кальций — 1,1%
                • Фосфор — 0,7%
                • Влажность — 9%
                • Таурин — 0,16%
                """;

        // 3. Состав и SEO
        String composition = "ИНГРЕДИЕНТЫ: Дегидрированное мясо (курица — 18%, индейка — 12%), кукуруза, пшеница, жир куриный, гидролизованные мясные белки, пробиотический комплекс ProStor+, клюква, сельдерей, юкка Шидигера, метионин, таурин.";
        String seoKeywords = "SIRIUS, корм для стерилизованных кошек, индейка, курица, 1,5 кг, сухой корм, премиум, ProStor+, cbhbec, rbht, ljvf";

        // 4. Строгие списки
        String category = "Сухой корм для кошек";
        String brand = "SIRIUS";
        String petFeatures = "Стерилизован";
        String animalSize = "Любой размер";
        String breed = "Для всех пород";
        String foodLine = "Неветеринарный корм";
        String country = "Россия";
        String compositionFeatures = "Пробиотический комплекс ProStor+ (для пищеварения), клюква (для мочевыводящей системы)";

        // Возвращаем объект со всеми 13 полями
        return new AiGeneratedData(
                title,
                shortDesc,
                fullDescription,
                composition,
                seoKeywords,
                category,
                brand,
                petFeatures,
                animalSize,
                breed,
                foodLine,
                country,
                compositionFeatures
        );
    }
}