package ru.zoo.zooflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.zoo.zooflow.entity.ProcessedSku;

@Repository
public interface ProcessedSkuRepository extends JpaRepository<ProcessedSku, Long> {

    // Spring Data JPA сам сгенерирует SQL-запрос (SELECT ... WHERE article = ?) на основе имени этого метода
    boolean existsByArticle(String article);
}