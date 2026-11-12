package ru.zoo.zooflow.integration.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.ExcelProduct;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelService {
    private static final Logger log = LoggerFactory.getLogger(ExcelService.class);

    // Жестко заданные индексы колонок
    private static final int ARTICLE_IDX = 0;  // Колонка A
    private static final int NAME_IDX = 13;    // Колонка N
    private static final int PRICE_IDX = 17;   // Колонка R

    public List<ExcelProduct> readProductsFromExcel(String filePath) {
        List<ExcelProduct> products = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // Берем первый лист

            if (sheet.getLastRowNum() < 1) {
                log.warn("Файл пуст или содержит только заголовки.");
                return products;
            }

            log.info("Начинаю чтение файла. Жесткие индексы: Артикул={}, Название={}, Цена={}", ARTICLE_IDX, NAME_IDX, PRICE_IDX);

            // Читаем строки, начиная со второй (индекс 1), пропуская шапку
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Берем данные строго из указанных колонок
                String article = getCellValueAsString(row.getCell(ARTICLE_IDX));
                String warehouseName = getCellValueAsString(row.getCell(NAME_IDX));
                double price = getCellValueAsDouble(row.getCell(PRICE_IDX));

                // Если артикул пустой — пропускаем строку (это мусорная строка)
                if (article.isBlank()) continue;

                products.add(new ExcelProduct(article, warehouseName, price));
            }

            log.info("Успешно прочитано {} товаров из файла {}", products.size(), filePath);

        } catch (Exception e) {
            log.error("Ошибка при чтении Excel: {}", e.getMessage(), e);
        }
        return products;
    }


    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> "";
        };
    }

    private double getCellValueAsDouble(Cell cell) {
        if (cell == null) return 0.0;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        try {
            return Double.parseDouble(cell.getStringCellValue().replace(",", "."));
        } catch (Exception e) {
            return 0.0;
        }
    }
}