package ru.zoo.zooflow.service;

import ru.zoo.zooflow.domain.AiGeneratedData;
import ru.zoo.zooflow.domain.ExcelProduct;

public interface AiService {
    AiGeneratedData generateCard(ExcelProduct product);
}