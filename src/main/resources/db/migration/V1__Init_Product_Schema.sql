-- V1__Init_Product_Schema.sql
-- Enterprise Product DB - Lean Architecture + Audit Trail

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. TABLE DEFINITIONS
CREATE TABLE categories (
    id UUID PRIMARY KEY,
    parent_id UUID REFERENCES categories(id),
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL,
    is_topping BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) DEFAULT 'SYSTEM',
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP
);

CREATE TABLE products (
    id UUID PRIMARY KEY,
    category_id UUID NOT NULL REFERENCES categories(id),
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(200) UNIQUE NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    has_variants BOOLEAN DEFAULT TRUE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) DEFAULT 'SYSTEM',
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP
);

CREATE TABLE product_variants (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id),
    sku VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    is_default BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) DEFAULT 'SYSTEM',
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP
);

CREATE TABLE product_addons (
    product_id UUID NOT NULL REFERENCES products(id),
    addon_product_id UUID NOT NULL REFERENCES products(id),
    max_quantity INT DEFAULT 5,
    PRIMARY KEY (product_id, addon_product_id)
);

CREATE TABLE ingredients (
    id UUID PRIMARY KEY,
    sku VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    base_unit VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE variant_ingredients (
    variant_id UUID NOT NULL REFERENCES product_variants(id),
    ingredient_id UUID NOT NULL REFERENCES ingredients(id),
    quantity DECIMAL(10,3) NOT NULL,
    PRIMARY KEY (variant_id, ingredient_id)
);

-- 2. CQRS READ MODEL (MATERIALIZED VIEW)
CREATE MATERIALIZED VIEW mv_pos_menu_catalog AS
SELECT 
    p.id AS product_id,
    p.category_id,
    p.name AS product_name,
    p.image_url,
    (
        SELECT COALESCE(jsonb_agg(
            jsonb_build_object(
                'variant_id', pv.id,
                'sku', pv.sku,
                'name', pv.name,
                'price', pv.price,
                'is_default', pv.is_default,
                'recipe', (
                    SELECT COALESCE(jsonb_agg(
                        jsonb_build_object('ingredient_id', vi.ingredient_id, 'quantity', vi.quantity)
                    ), '[]'::jsonb)
                    FROM variant_ingredients vi WHERE vi.variant_id = pv.id
                )
            )
        ), '[]'::jsonb)
        FROM product_variants pv 
        -- Đảm bảo không map các variant đã bị xóa mềm vào View
        WHERE pv.product_id = p.id AND pv.status = 'ACTIVE' AND pv.deleted_at IS NULL
    ) AS variants,
    (
        SELECT COALESCE(jsonb_agg(
            jsonb_build_object('addon_id', pa.addon_product_id, 'max_quantity', pa.max_quantity)
        ), '[]'::jsonb)
        FROM product_addons pa 
        WHERE pa.product_id = p.id
    ) AS allowed_addons,
    -- Cột Audit bắt buộc cho View
    CURRENT_TIMESTAMP AS last_refreshed_at
FROM products p
WHERE p.status = 'ACTIVE' AND p.deleted_at IS NULL;

-- 3. INDEXES
CREATE UNIQUE INDEX idx_mv_pos_menu_product_id ON mv_pos_menu_catalog(product_id);
CREATE INDEX idx_products_category ON products(category_id) WHERE deleted_at IS NULL;