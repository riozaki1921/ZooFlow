-- Таблица логов обработки
CREATE TABLE IF NOT EXISTS process_logs (
    id BIGSERIAL PRIMARY KEY,
    article VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Таблица уже обработанных артикулов (для защиты от дубликатов)
CREATE TABLE IF NOT EXISTS processed_skus (
  id BIGSERIAL PRIMARY KEY,
  article VARCHAR(255) NOT NULL UNIQUE,
  processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Индекс для быстрого поиска по артикулу
CREATE INDEX IF NOT EXISTS idx_processed_skus_article ON processed_skus(article);