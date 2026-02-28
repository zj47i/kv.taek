-- 동적 테이블 KV Store를 위한 테이블 생성 스크립트
-- 프로젝트별로 독립적인 KV Store 테이블을 생성할 수 있습니다

-- 프로젝트 A용 테이블
CREATE TABLE IF NOT EXISTS project_a_kv_store (
    `key` VARCHAR(255) NOT NULL,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT NULL,
    updated_at TIMESTAMP(6) DEFAULT NULL,
    PRIMARY KEY (`key`),
    INDEX idx_namespace (namespace),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 프로젝트 B용 테이블
CREATE TABLE IF NOT EXISTS project_b_kv_store (
    `key` VARCHAR(255) NOT NULL,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT NULL,
    updated_at TIMESTAMP(6) DEFAULT NULL,
    PRIMARY KEY (`key`),
    INDEX idx_namespace (namespace),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Analytics용 테이블
CREATE TABLE IF NOT EXISTS analytics_kv_store (
    `key` VARCHAR(255) NOT NULL,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT NULL,
    updated_at TIMESTAMP(6) DEFAULT NULL,
    PRIMARY KEY (`key`),
    INDEX idx_namespace (namespace),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 기존 budget_kv_store 테이블 (참고용)
-- CREATE TABLE IF NOT EXISTS budget_kv_store (
--     `key` VARCHAR(255) NOT NULL,
--     value TEXT,
--     namespace VARCHAR(255) NOT NULL,
--     created_at TIMESTAMP(6) DEFAULT NULL,
--     updated_at TIMESTAMP(6) DEFAULT NULL,
--     PRIMARY KEY (`key`),
--     INDEX idx_namespace (namespace)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 추가 프로젝트를 위한 템플릿
-- 새 프로젝트 추가 시 아래 템플릿을 복사하여 사용
/*
CREATE TABLE IF NOT EXISTS {프로젝트명}_kv_store (
    `key` VARCHAR(255) NOT NULL,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT NULL,
    updated_at TIMESTAMP(6) DEFAULT NULL,
    PRIMARY KEY (`key`),
    INDEX idx_namespace (namespace),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
*/
