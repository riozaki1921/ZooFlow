package ru.zoo.zooflow.mapper;

import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;
import ru.zoo.zooflow.domain.ReadyScriptPayload;
import ru.zoo.zooflow.integration.image.ImageFetcherService;
import ru.zoo.zooflow.dictionary.DictionaryService;

import java.util.List;

@Service
public class PayloadMapper {

    private final DictionaryService dictionary;
    private final ImageFetcherService imageFetcher;

    public PayloadMapper(DictionaryService dictionary, ImageFetcherService imageFetcher) {
        this.dictionary = dictionary;
        this.imageFetcher = imageFetcher;
    }

    public ReadyScriptPayload mapToPayload(ExcelProduct product, AiGeneratedData aiData) {

        // 1. Вычисляем ID категории и бренда через словарь
        int categoryId = dictionary.getCategoryId(aiData.category());
        int brandId = dictionary.getBrandId(aiData.brand());

        // 2. Применяем SEO-шаблоны (из ТЗ п. 4.3)
        String metaTitle = "{title} — купить | Зоодомик";
        String metaDescription = "Купить {title(100)} в интернет-магазине Зоодомик. Характеристики, наличие и доставка по России.";

        // 3. Вычисляем шаг корзины (из ТЗ п. 4.1)
        // Если в названии есть слово "пауч" или "1х24" — ставим 14, иначе 1.
        // КАКИЕ ВИДЫ ПАУЧЕЙ БЫВАЮТ??????
        int step = 1;
        String lowerName = product.warehouseName().toLowerCase();
        if (lowerName.contains("пауч") || lowerName.contains("1х24")) {
            step = 14;
        }

        List<String> images = imageFetcher.fetchImages(product);

        // 4. Собираем итоговый объект
        return new ReadyScriptPayload(
                product.article(),
                aiData.title(),
                product.price(),
                aiData.fullDescription(),
                aiData.composition(),
                metaTitle,
                metaDescription,
                aiData.seoKeywords(),
                categoryId,
                brandId,
                step,
                images
        );
    }
}