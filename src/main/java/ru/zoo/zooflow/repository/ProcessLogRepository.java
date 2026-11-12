package ru.zoo.zooflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.zoo.zooflow.entity.ProcessLog;

@Repository
public interface ProcessLogRepository extends JpaRepository<ProcessLog, Long> {
}