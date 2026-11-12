package ru.zoo.zooflow.integration.ai;

import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;

public interface AiService {
    AiGeneratedData generateCard(ExcelProduct product);
}