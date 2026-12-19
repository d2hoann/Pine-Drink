-- Pine Drink schema and seed data through V20.

-- Flyway runs this baseline for new databases. The original migrations remain in legacy/.

-- V1__create_ce_branch_schema.sql
-- Pine Drink - Company / Branch schema
-- Brand removed: this project is single-brand/multi-branch, not multi-brand.

CREATE TABLE ce_branch (
    id CHAR(36) NOT NULL PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(150) NULL,
    latitude DECIMAL(10, 7) NULL,
    longitude DECIMAL(10, 7) NULL,
    timezone VARCHAR(50) NOT NULL DEFAULT 'Asia/Ho_Chi_Minh',
    supports_pickup BOOLEAN NOT NULL DEFAULT TRUE,
    supports_delivery BOOLEAN NOT NULL DEFAULT FALSE,
    average_preparation_minutes INT NOT NULL DEFAULT 15,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ce_branch_code (code),
    INDEX idx_ce_branch_status (status),
    INDEX idx_ce_branch_location (latitude, longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ce_branch_hours (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    branch_id CHAR(36) NOT NULL,
    day_of_week TINYINT NOT NULL,
    open_time TIME NOT NULL,
    close_time TIME NOT NULL,
    is_closed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ce_branch_hours_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ce_branch_hours_branch_day (branch_id, day_of_week),
    INDEX idx_ce_branch_hours_branch (branch_id),
    CHECK (day_of_week BETWEEN 1 AND 7)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ce_pickup_time_slot (
    id CHAR(36) NOT NULL PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    slot_code VARCHAR(50) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    max_orders INT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ce_pickup_slot_branch_code (branch_id, slot_code),
    CONSTRAINT fk_ce_pickup_slot_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    INDEX idx_ce_pickup_slot_branch_status (branch_id, status),
    INDEX idx_ce_pickup_slot_time (branch_id, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ce_setting (
    id CHAR(36) NOT NULL PRIMARY KEY,
    scope_type VARCHAR(30) NOT NULL DEFAULT 'SYSTEM',
    branch_id CHAR(36) NULL,
    config_key VARCHAR(100) NOT NULL,
    config_value VARCHAR(500) NOT NULL,
    data_type VARCHAR(20) NOT NULL,
    description VARCHAR(255) NULL,
    is_runtime_editable BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ce_setting_scope_key (scope_type, branch_id, config_key),
    INDEX idx_ce_setting_branch (branch_id),
    CONSTRAINT fk_ce_setting_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    INDEX idx_ce_setting_key (config_key),
    INDEX idx_ce_setting_status (status),
    CHECK (scope_type IN ('SYSTEM', 'BRANCH')),
    CHECK ((scope_type = 'SYSTEM' AND branch_id IS NULL) OR (scope_type = 'BRANCH' AND branch_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V2__create_ia_identity_access_schema.sql
-- Pine Drink - Identity & Access schema

CREATE TABLE ia_account (
    id CHAR(36) NOT NULL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    auth_provider VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
    provider_id VARCHAR(150) NULL,
    has_local_password BOOLEAN NOT NULL DEFAULT TRUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NULL,
    phone VARCHAR(20) NULL,
    avatar_url VARCHAR(500) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ia_account_username (username),
    UNIQUE KEY uk_ia_account_email (email),
    UNIQUE KEY uk_ia_account_phone (phone),
    UNIQUE KEY uk_ia_account_provider (auth_provider, provider_id),
    INDEX idx_ia_account_auth_provider (auth_provider),
    INDEX idx_ia_account_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_role (
    id CHAR(36) NOT NULL PRIMARY KEY,
    code VARCHAR(80) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(255) NULL,
    role_type VARCHAR(30) NOT NULL DEFAULT 'SYSTEM',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ia_role_code (code),
    INDEX idx_ia_role_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_permission (
    id CHAR(36) NOT NULL PRIMARY KEY,
    code VARCHAR(120) NOT NULL,
    name VARCHAR(150) NOT NULL,
    module VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ia_permission_code (code),
    INDEX idx_ia_permission_module_status (module, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_role_permission (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    role_id CHAR(36) NOT NULL,
    permission_id CHAR(36) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ia_role_permission (role_id, permission_id),
    CONSTRAINT fk_ia_role_permission_role FOREIGN KEY (role_id) REFERENCES ia_role(id) ON DELETE CASCADE,
    CONSTRAINT fk_ia_role_permission_permission FOREIGN KEY (permission_id) REFERENCES ia_permission(id) ON DELETE CASCADE,
    INDEX idx_ia_role_permission_role (role_id),
    INDEX idx_ia_role_permission_permission (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_scope (
    id CHAR(36) NOT NULL PRIMARY KEY,
    scope_type VARCHAR(30) NOT NULL,
    branch_id CHAR(36) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ia_scope_unique (scope_type, branch_id),
    INDEX idx_ia_scope_type_status (scope_type, status),
    INDEX idx_ia_scope_branch_status (branch_id, status),
    CONSTRAINT fk_ia_scope_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    CHECK (scope_type IN ('SYSTEM', 'BRANCH')),
    CHECK ((scope_type = 'SYSTEM' AND branch_id IS NULL) OR (scope_type = 'BRANCH' AND branch_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_account_role_assignment (
    id CHAR(36) NOT NULL PRIMARY KEY,
    account_id CHAR(36) NOT NULL,
    role_id CHAR(36) NOT NULL,
    scope_id CHAR(36) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_by CHAR(36) NULL,
    expires_at DATETIME NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ia_account_role_scope (account_id, role_id, scope_id),
    CONSTRAINT fk_ia_ara_account FOREIGN KEY (account_id) REFERENCES ia_account(id) ON DELETE CASCADE,
    CONSTRAINT fk_ia_ara_role FOREIGN KEY (role_id) REFERENCES ia_role(id) ON DELETE RESTRICT,
    CONSTRAINT fk_ia_ara_scope FOREIGN KEY (scope_id) REFERENCES ia_scope(id) ON DELETE RESTRICT,
    INDEX idx_ia_ara_account_status (account_id, status),
    INDEX idx_ia_ara_role_scope (role_id, scope_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_audit_log (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    actor_account_id CHAR(36) NULL,
    action VARCHAR(100) NOT NULL,
    module VARCHAR(80) NOT NULL,
    target_type VARCHAR(80) NULL,
    target_id CHAR(36) NULL,
    branch_id CHAR(36) NULL,
    ip_address VARCHAR(64) NULL,
    user_agent VARCHAR(500) NULL,
    before_data JSON NULL,
    after_data JSON NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ia_audit_actor FOREIGN KEY (actor_account_id) REFERENCES ia_account(id) ON DELETE SET NULL,
    INDEX idx_ia_audit_actor_created (actor_account_id, created_at),
    INDEX idx_ia_audit_target (target_type, target_id),
    INDEX idx_ia_audit_branch_created (branch_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ia_refresh_token (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    account_id CHAR(36) NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    device_info VARCHAR(255) NULL,
    ip_address VARCHAR(64) NULL,
    expires_at DATETIME NOT NULL,
    revoked_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ia_refresh_token_account FOREIGN KEY (account_id) REFERENCES ia_account(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ia_refresh_token_hash (token_hash),
    INDEX idx_ia_refresh_token_account_expires (account_id, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V3__create_cu_customer_schema.sql
-- Pine Drink - Customer schema

CREATE TABLE cu_customer_profile (
    id CHAR(36) NOT NULL PRIMARY KEY,
    account_id CHAR(36) NOT NULL,
    customer_code VARCHAR(50) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(150) NULL,
    date_of_birth DATE NULL,
    gender VARCHAR(20) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_cu_customer_account (account_id),
    UNIQUE KEY uk_cu_customer_code (customer_code),
    CONSTRAINT fk_cu_customer_account FOREIGN KEY (account_id) REFERENCES ia_account(id) ON DELETE CASCADE,
    INDEX idx_cu_customer_phone (phone),
    INDEX idx_cu_customer_email (email),
    INDEX idx_cu_customer_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cu_customer_address (
    id CHAR(36) NOT NULL PRIMARY KEY,
    customer_id CHAR(36) NOT NULL,
    receiver_name VARCHAR(150) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    ward VARCHAR(100) NULL,
    district VARCHAR(100) NULL,
    city VARCHAR(100) NULL,
    latitude DECIMAL(10, 7) NULL,
    longitude DECIMAL(10, 7) NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_cu_address_customer FOREIGN KEY (customer_id) REFERENCES cu_customer_profile(id) ON DELETE CASCADE,
    INDEX idx_cu_address_customer_status (customer_id, status),
    INDEX idx_cu_address_default (customer_id, is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cu_loyalty_account (
    id CHAR(36) NOT NULL PRIMARY KEY,
    customer_id CHAR(36) NOT NULL,
    tier VARCHAR(30) NOT NULL DEFAULT 'SILVER',
    points_balance INT NOT NULL DEFAULT 0,
    lifetime_points INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_cu_loyalty_customer (customer_id),
    CONSTRAINT fk_cu_loyalty_customer FOREIGN KEY (customer_id) REFERENCES cu_customer_profile(id) ON DELETE CASCADE,
    INDEX idx_cu_loyalty_tier (tier),
    CHECK (points_balance >= 0),
    CHECK (lifetime_points >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cu_loyalty_point_history (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    loyalty_account_id CHAR(36) NOT NULL,
    order_id CHAR(36) NULL,
    transaction_type VARCHAR(30) NOT NULL,
    points INT NOT NULL,
    balance_after INT NOT NULL,
    reason VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_cu_point_history_loyalty FOREIGN KEY (loyalty_account_id) REFERENCES cu_loyalty_account(id) ON DELETE CASCADE,
    INDEX idx_cu_point_history_loyalty_created (loyalty_account_id, created_at),
    INDEX idx_cu_point_history_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V4__create_pr_menu_schema.sql
-- Pine Drink - Product Catalog and Menu schema

CREATE TABLE pr_category (
    id CHAR(36) NOT NULL PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(255) NULL,
    image_url VARCHAR(500) NULL,
    display_order INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_pr_category_code (code),
    INDEX idx_pr_category_status_order (status, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pr_product (
    id CHAR(36) NOT NULL PRIMARY KEY,
    category_id CHAR(36) NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500) NULL,
    image_url VARCHAR(500) NULL,
    base_price DECIMAL(12,2) NOT NULL,
    preparation_minutes INT NOT NULL DEFAULT 10,
    is_featured BOOLEAN NOT NULL DEFAULT FALSE,
    is_best_seller BOOLEAN NOT NULL DEFAULT FALSE,
    available_ice_levels VARCHAR(50) NOT NULL DEFAULT '0,30,50,70,100',
    available_sugar_levels VARCHAR(50) NOT NULL DEFAULT '0,30,50,70,100',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_pr_product_code (code),
    CONSTRAINT fk_pr_product_category FOREIGN KEY (category_id) REFERENCES pr_category(id) ON DELETE RESTRICT,
    INDEX idx_pr_product_category_status (category_id, status),
    INDEX idx_pr_product_status (status),
    INDEX idx_pr_product_featured (is_featured, status),
    CHECK (base_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pr_product_variant (
    id CHAR(36) NOT NULL PRIMARY KEY,
    product_id CHAR(36) NOT NULL,
    variant_code VARCHAR(50) NOT NULL,
    variant_name VARCHAR(100) NOT NULL,
    size_label VARCHAR(30) NOT NULL,
    price_delta DECIMAL(12,2) NOT NULL DEFAULT 0,
    display_order INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_pr_variant_product_code (product_id, variant_code),
    CONSTRAINT fk_pr_variant_product FOREIGN KEY (product_id) REFERENCES pr_product(id) ON DELETE CASCADE,
    INDEX idx_pr_variant_product_status_order (product_id, status, display_order),
    INDEX idx_pr_variant_status (status),
    INDEX idx_pr_variant_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pr_topping (
    id CHAR(36) NOT NULL PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    image_url VARCHAR(500) NULL,
    group_name VARCHAR(100) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_pr_topping_code (code),
    INDEX idx_pr_topping_status (status),
    CHECK (price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pr_product_topping (
    id CHAR(36) NOT NULL PRIMARY KEY,
    product_id CHAR(36) NOT NULL,
    topping_id CHAR(36) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    max_quantity INT NOT NULL DEFAULT 3,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_pr_product_topping (product_id, topping_id),
    CONSTRAINT fk_pr_product_topping_product FOREIGN KEY (product_id) REFERENCES pr_product(id) ON DELETE CASCADE,
    CONSTRAINT fk_pr_product_topping_topping FOREIGN KEY (topping_id) REFERENCES pr_topping(id) ON DELETE RESTRICT,
    INDEX idx_pr_product_topping_product_status (product_id, status),
    INDEX idx_pr_product_topping_topping (topping_id),
    CHECK (max_quantity >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mn_branch_product_availability (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    branch_id CHAR(36) NOT NULL,
    product_id CHAR(36) NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    sale_price DECIMAL(12,2) NULL,
    sold_out_reason VARCHAR(255) NULL,
    available_from DATETIME NULL,
    available_to DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_mn_branch_product (branch_id, product_id),
    CONSTRAINT fk_mn_branch_product_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    CONSTRAINT fk_mn_branch_product_product FOREIGN KEY (product_id) REFERENCES pr_product(id) ON DELETE CASCADE,
    INDEX idx_mn_branch_product_branch_available (branch_id, is_available),
    INDEX idx_mn_branch_product_product (product_id),
    CHECK (sale_price IS NULL OR sale_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mn_branch_topping_availability (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    branch_id CHAR(36) NOT NULL,
    topping_id CHAR(36) NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    sold_out_reason VARCHAR(255) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    UNIQUE KEY uk_mn_branch_topping (branch_id, topping_id),
    CONSTRAINT fk_mn_branch_topping_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    CONSTRAINT fk_mn_branch_topping_topping FOREIGN KEY (topping_id) REFERENCES pr_topping(id) ON DELETE CASCADE,
    INDEX idx_mn_branch_topping_branch_available (branch_id, is_available)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V5__create_ca_cart_schema.sql
-- Pine Drink - Cart schema

CREATE TABLE ca_cart (
    id CHAR(36) NOT NULL PRIMARY KEY,
    customer_id CHAR(36) NULL,
    branch_id CHAR(36) NOT NULL,
    session_id VARCHAR(120) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ca_cart_customer FOREIGN KEY (customer_id) REFERENCES cu_customer_profile(id) ON DELETE CASCADE,
    CONSTRAINT fk_ca_cart_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE RESTRICT,
    INDEX idx_ca_cart_customer_status (customer_id, status),
    INDEX idx_ca_cart_session_status (session_id, status),
    INDEX idx_ca_cart_branch (branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ca_cart_item (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    cart_id CHAR(36) NOT NULL,
    product_id CHAR(36) NOT NULL,
    variant_id CHAR(36) NULL,
    quantity INT NOT NULL,
    sugar_level VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    ice_level VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    note VARCHAR(255) NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ca_item_cart FOREIGN KEY (cart_id) REFERENCES ca_cart(id) ON DELETE CASCADE,
    CONSTRAINT fk_ca_item_product FOREIGN KEY (product_id) REFERENCES pr_product(id) ON DELETE RESTRICT,
    CONSTRAINT fk_ca_item_variant FOREIGN KEY (variant_id) REFERENCES pr_product_variant(id) ON DELETE SET NULL,
    INDEX idx_ca_item_cart (cart_id),
    INDEX idx_ca_item_product (product_id),
    CHECK (quantity > 0),
    CHECK (unit_price >= 0),
    CHECK (total_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ca_cart_item_topping (
    id CHAR(36) NOT NULL PRIMARY KEY,
    cart_item_id CHAR(36) NOT NULL,
    topping_id CHAR(36) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ca_item_topping_item FOREIGN KEY (cart_item_id) REFERENCES ca_cart_item(id) ON DELETE CASCADE,
    CONSTRAINT fk_ca_item_topping_topping FOREIGN KEY (topping_id) REFERENCES pr_topping(id) ON DELETE RESTRICT,
    INDEX idx_ca_item_topping_item (cart_item_id),
    INDEX idx_ca_item_topping_topping (topping_id),
    CHECK (quantity > 0),
    CHECK (unit_price >= 0),
    CHECK (total_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V6__create_od_order_schema.sql
-- Pine Drink - Order schema

CREATE TABLE od_order (
    id CHAR(36) NOT NULL PRIMARY KEY,
    order_code VARCHAR(50) NOT NULL,
    branch_id CHAR(36) NOT NULL,
    customer_id CHAR(36) NULL,
    customer_name VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    customer_email VARCHAR(150) NULL,
    order_type VARCHAR(30) NOT NULL DEFAULT 'PICKUP',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_method VARCHAR(50) NULL,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
    subtotal_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    delivery_fee DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    pickup_time DATETIME NULL,
    delivery_address VARCHAR(255) NULL,
    note VARCHAR(500) NULL,
    confirmed_at DATETIME NULL,
    prepared_at DATETIME NULL,
    ready_at DATETIME NULL,
    delivering_at DATETIME NULL,
    delivered_at DATETIME NULL,
    completed_at DATETIME NULL,
    cancelled_at DATETIME NULL,
    rejected_at DATETIME NULL,
    cancel_reason VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_od_order_code (order_code),
    CONSTRAINT fk_od_order_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE RESTRICT,
    CONSTRAINT fk_od_order_customer FOREIGN KEY (customer_id) REFERENCES cu_customer_profile(id) ON DELETE SET NULL,
    INDEX idx_od_order_customer_created (customer_id, created_at),
    INDEX idx_od_order_branch_created (branch_id, created_at),
    INDEX idx_od_order_branch_status_created (branch_id, status, created_at),
    INDEX idx_od_order_branch_type_status_created (branch_id, order_type, status, created_at),
    INDEX idx_od_order_branch_payment_created (branch_id, payment_method, created_at),
    INDEX idx_od_order_branch_payment_status_created (branch_id, payment_status, created_at),
    CHECK (status IN ('PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'DELIVERING', 'COMPLETED', 'CANCELLED', 'REJECTED')),
    CHECK (payment_method IS NULL OR payment_method IN ('CASH', 'COD', 'VNPAY', 'MOMO', 'BANK_TRANSFER')),
    CHECK (subtotal_amount >= 0),
    CHECK (discount_amount >= 0),
    CHECK (delivery_fee >= 0),
    CHECK (total_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE od_order_delivery (
    id CHAR(36) NOT NULL PRIMARY KEY,
    order_id CHAR(36) NOT NULL,
    shipper_id CHAR(36) NULL,
    receiver_name VARCHAR(150) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    delivery_address VARCHAR(255) NOT NULL,
    delivery_note VARCHAR(500) NULL,
    delivery_fee DECIMAL(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    assigned_at DATETIME NULL,
    picked_up_at DATETIME NULL,
    delivered_at DATETIME NULL,
    failed_at DATETIME NULL,
    fail_reason VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_od_order_delivery_order (order_id),
    CONSTRAINT fk_od_order_delivery_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE CASCADE,
    CONSTRAINT fk_od_order_delivery_shipper FOREIGN KEY (shipper_id) REFERENCES ia_account(id) ON DELETE SET NULL,
    INDEX idx_od_order_delivery_shipper_status_created (shipper_id, status, created_at),
    INDEX idx_od_order_delivery_status_created (status, created_at),
    CHECK (delivery_fee >= 0),
    CHECK (status IN ('PENDING', 'ASSIGNED', 'PICKED_UP', 'DELIVERING', 'DELIVERED', 'FAILED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE od_order_item (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    order_id CHAR(36) NOT NULL,
    product_id CHAR(36) NULL,
    variant_id CHAR(36) NULL,
    product_code VARCHAR(50) NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    variant_name VARCHAR(100) NULL,
    quantity INT NOT NULL,
    sugar_level VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    ice_level VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    note VARCHAR(255) NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_od_item_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE CASCADE,
    CONSTRAINT fk_od_item_product FOREIGN KEY (product_id) REFERENCES pr_product(id) ON DELETE SET NULL,
    CONSTRAINT fk_od_item_variant FOREIGN KEY (variant_id) REFERENCES pr_product_variant(id) ON DELETE SET NULL,
    INDEX idx_od_item_order (order_id),
    INDEX idx_od_item_product (product_id),
    CHECK (quantity > 0),
    CHECK (unit_price >= 0),
    CHECK (total_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE od_order_item_topping (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    order_item_id CHAR(36) NOT NULL,
    topping_id CHAR(36) NULL,
    topping_code VARCHAR(50) NOT NULL,
    topping_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_od_item_topping_item FOREIGN KEY (order_item_id) REFERENCES od_order_item(id) ON DELETE CASCADE,
    CONSTRAINT fk_od_item_topping_topping FOREIGN KEY (topping_id) REFERENCES pr_topping(id) ON DELETE SET NULL,
    INDEX idx_od_item_topping_item (order_item_id),
    CHECK (quantity > 0),
    CHECK (unit_price >= 0),
    CHECK (total_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE od_order_status_history (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    order_id CHAR(36) NOT NULL,
    old_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    reason VARCHAR(255) NULL,
    changed_by CHAR(36) NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_od_status_history_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE CASCADE,
    CONSTRAINT fk_od_status_history_actor FOREIGN KEY (changed_by) REFERENCES ia_account(id) ON DELETE SET NULL,
    INDEX idx_od_status_history_order_changed (order_id, changed_at),
    INDEX idx_od_status_history_status (new_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V7__create_vc_payment_schema.sql
-- Pine Drink - Voucher and Payment schema

CREATE TABLE vc_voucher (
    id CHAR(36) NOT NULL PRIMARY KEY,
    code VARCHAR(80) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500) NULL,
    discount_type VARCHAR(30) NOT NULL,
    discount_value DECIMAL(12,2) NOT NULL,
    max_discount_amount DECIMAL(12,2) NULL,
    min_order_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    usage_limit INT NULL,
    used_count INT NOT NULL DEFAULT 0,
    usage_limit_per_customer INT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_vc_voucher_code (code),
    INDEX idx_vc_voucher_status_time (status, start_at, end_at),
    CHECK (discount_value >= 0),
    CHECK (max_discount_amount IS NULL OR max_discount_amount >= 0),
    CHECK (min_order_amount >= 0),
    CHECK (used_count >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vc_voucher_branch (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    voucher_id CHAR(36) NOT NULL,
    branch_id CHAR(36) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_vc_voucher_branch (voucher_id, branch_id),
    CONSTRAINT fk_vc_voucher_branch_voucher FOREIGN KEY (voucher_id) REFERENCES vc_voucher(id) ON DELETE CASCADE,
    CONSTRAINT fk_vc_voucher_branch_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vc_voucher_usage (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    voucher_id CHAR(36) NOT NULL,
    order_id CHAR(36) NOT NULL,
    customer_id CHAR(36) NULL,
    discount_amount DECIMAL(12,2) NOT NULL,
    used_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_vc_usage_voucher_order (voucher_id, order_id),
    CONSTRAINT fk_vc_usage_voucher FOREIGN KEY (voucher_id) REFERENCES vc_voucher(id) ON DELETE RESTRICT,
    CONSTRAINT fk_vc_usage_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE CASCADE,
    CONSTRAINT fk_vc_usage_customer FOREIGN KEY (customer_id) REFERENCES cu_customer_profile(id) ON DELETE SET NULL,
    INDEX idx_vc_usage_customer_voucher (customer_id, voucher_id),
    INDEX idx_vc_usage_voucher_used (voucher_id, used_at),
    CHECK (discount_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE py_payment_intent (
    id CHAR(36) NOT NULL PRIMARY KEY,
    order_id CHAR(36) NOT NULL,
    provider VARCHAR(50) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'VND',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    request_payload JSON NULL,
    response_payload JSON NULL,
    expires_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_py_intent_order_provider (order_id, provider),
    CONSTRAINT fk_py_intent_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE CASCADE,
    INDEX idx_py_intent_status_created (status, created_at),
    CHECK (amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE py_transaction (
    id CHAR(36) NOT NULL PRIMARY KEY,
    order_id CHAR(36) NOT NULL,
    payment_intent_id CHAR(36) NULL,
    transaction_code VARCHAR(100) NOT NULL,
    provider VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'VND',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    paid_at DATETIME NULL,
    failed_reason VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_py_transaction_code (transaction_code),
    CONSTRAINT fk_py_transaction_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE RESTRICT,
    CONSTRAINT fk_py_transaction_intent FOREIGN KEY (payment_intent_id) REFERENCES py_payment_intent(id) ON DELETE SET NULL,
    INDEX idx_py_transaction_order (order_id),
    INDEX idx_py_transaction_status_created (status, created_at),
    CHECK (amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE py_callback_log (
    id CHAR(36) NOT NULL PRIMARY KEY,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    provider VARCHAR(50) NOT NULL,
    transaction_code VARCHAR(100) NULL,
    request_id VARCHAR(120) NULL,
    raw_payload JSON NOT NULL,
    signature_valid BOOLEAN NOT NULL DEFAULT FALSE,
    processing_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    error_message VARCHAR(500) NULL,
    received_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    processed_at DATETIME NULL,
    UNIQUE KEY uk_py_callback_provider_request (provider, request_id),
    INDEX idx_py_callback_transaction (transaction_code),
    INDEX idx_py_callback_status_received (processing_status, received_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE py_refund (
    id CHAR(36) NOT NULL PRIMARY KEY,
    transaction_id CHAR(36) NOT NULL,
    refund_code VARCHAR(100) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    reason VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    requested_by CHAR(36) NULL,
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    completed_at DATETIME NULL,
    UNIQUE KEY uk_py_refund_code (refund_code),
    CONSTRAINT fk_py_refund_transaction FOREIGN KEY (transaction_id) REFERENCES py_transaction(id) ON DELETE RESTRICT,
    CONSTRAINT fk_py_refund_requested_by FOREIGN KEY (requested_by) REFERENCES ia_account(id) ON DELETE SET NULL,
    INDEX idx_py_refund_transaction (transaction_id),
    INDEX idx_py_refund_status (status),
    CHECK (amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V8__create_nt_rp_pf_schema.sql
-- Pine Drink - Notification, Report, Platform and Chat schema

CREATE TABLE nt_notification (
    id CHAR(36) NOT NULL PRIMARY KEY,
    recipient_account_id CHAR(36) NULL,
    branch_id CHAR(36) NULL,
    notification_type VARCHAR(80) NOT NULL,
    title VARCHAR(180) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    channel VARCHAR(30) NOT NULL DEFAULT 'IN_APP',
    status VARCHAR(30) NOT NULL DEFAULT 'UNREAD',
    reference_type VARCHAR(80) NULL,
    reference_id CHAR(36) NULL,
    metadata JSON NULL,
    sent_at DATETIME NULL,
    read_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_nt_notification_account FOREIGN KEY (recipient_account_id) REFERENCES ia_account(id) ON DELETE CASCADE,
    CONSTRAINT fk_nt_notification_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE CASCADE,
    INDEX idx_nt_notification_recipient_status_created (recipient_account_id, status, created_at),
    INDEX idx_nt_notification_reference (reference_type, reference_id),
    INDEX idx_nt_notification_branch_created (branch_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE nt_template (
    id CHAR(36) NOT NULL PRIMARY KEY,
    template_code VARCHAR(100) NOT NULL,
    channel VARCHAR(30) NOT NULL,
    subject VARCHAR(180) NULL,
    body TEXT NOT NULL,
    variables JSON NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_nt_template_code_channel (template_code, channel),
    INDEX idx_nt_template_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ch_room (
    id CHAR(36) NOT NULL PRIMARY KEY,
    room_code VARCHAR(50) NOT NULL,
    room_type VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER_SUPPORT',
    customer_account_id CHAR(36) NOT NULL,
    branch_id CHAR(36) NULL,
    order_id CHAR(36) NULL,
    title VARCHAR(150) NULL,
    last_message_at DATETIME NULL,
    last_message_preview VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ch_room_code (room_code),
    UNIQUE KEY uk_ch_room_order_customer (order_id, customer_account_id),
    INDEX idx_ch_room_customer_status (customer_account_id, status),
    INDEX idx_ch_room_branch_status (branch_id, status),
    INDEX idx_ch_room_last_message_at (last_message_at),
    CONSTRAINT fk_ch_room_customer_account FOREIGN KEY (customer_account_id) REFERENCES ia_account(id) ON DELETE CASCADE,
    CONSTRAINT fk_ch_room_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE SET NULL,
    CONSTRAINT fk_ch_room_order FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ch_message (
    id CHAR(36) NOT NULL PRIMARY KEY,
    room_id CHAR(36) NOT NULL,
    sender_account_id CHAR(36) NOT NULL,
    message_type VARCHAR(30) NOT NULL DEFAULT 'TEXT',
    content TEXT NULL,
    metadata JSON NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    INDEX idx_ch_message_room_created_at (room_id, created_at),
    INDEX idx_ch_message_sender_created_at (sender_account_id, created_at),
    CONSTRAINT fk_ch_message_room FOREIGN KEY (room_id) REFERENCES ch_room(id) ON DELETE CASCADE,
    CONSTRAINT fk_ch_message_sender_account FOREIGN KEY (sender_account_id) REFERENCES ia_account(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rp_export_request (
    id CHAR(36) NOT NULL PRIMARY KEY,
    branch_id CHAR(36) NULL,
    requested_by CHAR(36) NOT NULL,
    report_type VARCHAR(80) NOT NULL,
    file_format VARCHAR(20) NOT NULL DEFAULT 'XLSX',
    filters JSON NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    file_url VARCHAR(500) NULL,
    error_message VARCHAR(500) NULL,
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at DATETIME NULL,
    completed_at DATETIME NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_rp_export_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id) ON DELETE SET NULL,
    CONSTRAINT fk_rp_export_requested_by FOREIGN KEY (requested_by) REFERENCES ia_account(id) ON DELETE RESTRICT,
    INDEX idx_rp_export_requested_status (requested_by, status, requested_at),
    INDEX idx_rp_export_type_requested (report_type, requested_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pf_outbox_event (
    id CHAR(36) NOT NULL PRIMARY KEY,
    event_type VARCHAR(120) NOT NULL,
    aggregate_type VARCHAR(80) NOT NULL,
    aggregate_id CHAR(36) NOT NULL,
    branch_id CHAR(36) NULL,
    routing_key VARCHAR(150) NOT NULL,
    payload JSON NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    retry_count INT NOT NULL DEFAULT 0,
    max_retries INT NOT NULL DEFAULT 5,
    next_retry_at DATETIME NULL,
    locked_by VARCHAR(100) NULL,
    locked_at DATETIME NULL,
    published_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    last_error VARCHAR(1000) NULL,
    INDEX idx_pf_outbox_status_retry (status, next_retry_at, created_at),
    INDEX idx_pf_outbox_aggregate (aggregate_type, aggregate_id),
    INDEX idx_pf_outbox_branch_created (branch_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pf_idempotency_key (
    id CHAR(36) NOT NULL PRIMARY KEY,
    idempotency_key VARCHAR(150) NOT NULL,
    request_hash VARCHAR(255) NOT NULL,
    response_body JSON NULL,
    http_status INT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PROCESSING',
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_pf_idempotency_key (idempotency_key),
    INDEX idx_pf_idempotency_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V9__create_daily_stock_schema.sql
-- Pine Drink - Daily sellable stock schema
-- Tracks how many cups of each product variant a branch can sell per day.

CREATE TABLE ce_branch_variant_daily_stock (
    id CHAR(36) NOT NULL PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    variant_id CHAR(36) NOT NULL,
    stock_date DATE NOT NULL,
    daily_quantity INT NOT NULL DEFAULT 0,
    sold_quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    UNIQUE KEY uk_ce_branch_variant_stock_date (branch_id, variant_id, stock_date),
    CONSTRAINT fk_ce_branch_variant_daily_stock_branch
        FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    CONSTRAINT fk_ce_branch_variant_daily_stock_variant
        FOREIGN KEY (variant_id) REFERENCES pr_product_variant(id),
    INDEX idx_ce_branch_variant_daily_stock_branch_date (branch_id, stock_date),
    INDEX idx_ce_branch_variant_daily_stock_variant_date (variant_id, stock_date),
    CHECK (daily_quantity >= 0),
    CHECK (sold_quantity >= 0),
    CHECK (reserved_quantity >= 0),
    CHECK (sold_quantity + reserved_quantity <= daily_quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ce_branch_variant_stock_log (
    id CHAR(36) NOT NULL PRIMARY KEY,
    daily_stock_id CHAR(36) NOT NULL,
    order_id CHAR(36) NULL,
    action_type VARCHAR(40) NOT NULL,
    quantity INT NOT NULL,
    before_daily_quantity INT NOT NULL,
    after_daily_quantity INT NOT NULL,
    before_sold_quantity INT NOT NULL,
    after_sold_quantity INT NOT NULL,
    before_reserved_quantity INT NOT NULL,
    after_reserved_quantity INT NOT NULL,
    reason VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_ce_branch_variant_stock_log_daily_stock FOREIGN KEY (daily_stock_id) REFERENCES ce_branch_variant_daily_stock(id) ON DELETE CASCADE,
    CONSTRAINT fk_ce_branch_variant_stock_log_order
        FOREIGN KEY (order_id) REFERENCES od_order(id) ON DELETE SET NULL,
    INDEX idx_ce_branch_variant_stock_log_stock_created (daily_stock_id, created_at),
    INDEX idx_ce_branch_variant_stock_log_order (order_id),
    INDEX idx_ce_branch_variant_stock_log_action_created (action_type, created_at),
    CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- V10__init_data.sql
-- Pine Drink - Seed data (initial data required for application startup)
-- Uses deterministic UUIDs for all seed records.
-- Password hash is BCrypt (cost 10) compatible with Spring Security's BCryptPasswordEncoder.
-- $2b$ prefix is interchangeable with $2a$ in Spring Security 6.x.

-- ============================================================
-- 1. System scope (covers all branches)
-- ============================================================
INSERT INTO ia_scope (id, scope_type, branch_id, status, created_at, created_by)
VALUES ('00000000-0000-0000-0000-000000000010', 'SYSTEM', NULL, 'ACTIVE', NOW(), NULL)
ON DUPLICATE KEY UPDATE scope_type = VALUES(scope_type);

-- ============================================================
-- 2. Default roles
-- ============================================================
INSERT INTO ia_role (id, code, name, description, role_type, status, created_at, created_by, updated_at, updated_by)
VALUES
    ('00000000-0000-0000-0000-000000000020', 'ADMIN', 'Administrator', 'Full system access', 'SYSTEM', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000021', 'MANAGER', 'Manager', 'Branch management access', 'SYSTEM', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000022', 'CUSTOMER', 'Customer', 'Default role for registered customers', 'SYSTEM', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000023', 'DELIVERY', 'Delivery Staff', 'Delivery personnel access', 'SYSTEM', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE name = VALUES(name), updated_at = NOW();

-- ============================================================
-- 3. Admin account
--    username : admin
--    password : 123456789 (BCrypt hash, cost 10)
-- ============================================================
INSERT INTO ia_account (id, username, password, full_name, email, phone, avatar_url, status, last_login_at, created_at, created_by, updated_at, updated_by)
VALUES ('00000000-0000-0000-0000-000000000030', 'admin', '$2b$10$ryeIkqDKUYWjzeoQzzHgc.QlzkMFWtIr1khgnnpWmelM3HNZh8jui', 'Administrator', 'admin@pine-drink.com', NULL, NULL, 'ACTIVE', NULL, NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), updated_at = NOW();

-- ============================================================
-- 4. Role assignment: admin -> ADMIN role -> SYSTEM scope
-- ============================================================
INSERT INTO ia_account_role_assignment (id, account_id, role_id, scope_id, status, assigned_at, assigned_by, expires_at)
VALUES ('00000000-0000-0000-0000-000000000040', '00000000-0000-0000-0000-000000000030', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000010', 'ACTIVE', NOW(), NULL, NULL)
ON DUPLICATE KEY UPDATE status = VALUES(status), assigned_at = VALUES(assigned_at);

-- ============================================================
-- 5. Admin customer profile (required by cart/order/address modules)
-- ============================================================
INSERT INTO cu_customer_profile (id, account_id, customer_code, full_name, phone, email, date_of_birth, gender, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000050', '00000000-0000-0000-0000-000000000030', 'KH-ADMIN-000001', 'Administrator', NULL, 'admin@pine-drink.com', NULL, NULL, 'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), updated_at = NOW();

-- V11__seed_permissions_and_role_permissions.sql
-- Pine Drink - Official permission and role-permission seed
-- Scoped to modules that are implemented in the current codebase.
-- Deterministic UUIDs, idempotent (ON DUPLICATE KEY UPDATE).

-- ============================================================
-- 1. Permissions for implemented modules
-- Controllers currently covered:
-- - AccountController
-- - BranchController
-- - ProfileController
-- - CusAddressController
-- - FileController
-- - GeocodingController
-- ============================================================
INSERT INTO ia_permission (id, code, name, module, description, status, created_at, created_by, updated_at, updated_by)
VALUES
    -- ACCOUNT
    ('00000000-0000-0000-0000-000000000201', 'ACCOUNT_VIEW', 'View accounts', 'ACCOUNT', 'View account list and account detail', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000202', 'ACCOUNT_CREATE', 'Create accounts', 'ACCOUNT', 'Create new internal accounts', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000203', 'ACCOUNT_UPDATE', 'Update accounts', 'ACCOUNT', 'Update basic account information', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000204', 'ACCOUNT_CHANGE_STATUS', 'Change account status', 'ACCOUNT', 'Activate, inactivate, or lock accounts', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000205', 'ACCOUNT_RESET_PASSWORD', 'Reset account password', 'ACCOUNT', 'Reset another account password', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000206', 'ACCOUNT_ROLE_VIEW', 'View account roles', 'ACCOUNT', 'View role assignments of an account', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000207', 'ACCOUNT_ROLE_ASSIGN', 'Assign account roles', 'ACCOUNT', 'Assign roles to an account', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000208', 'ACCOUNT_ROLE_REVOKE', 'Revoke account roles', 'ACCOUNT', 'Revoke role assignments from an account', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- BRANCH
    ('00000000-0000-0000-0000-000000000211', 'BRANCH_VIEW', 'View branches', 'BRANCH', 'View branch detail and branch list by branch', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000212', 'BRANCH_CREATE', 'Create branches', 'BRANCH', 'Create new branches', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000213', 'BRANCH_UPDATE', 'Update branches', 'BRANCH', 'Update branch information', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000214', 'BRANCH_DELETE', 'Delete branches', 'BRANCH', 'Soft delete branches', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- PROFILE
    ('00000000-0000-0000-0000-000000000221', 'PROFILE_VIEW', 'View own profile', 'PROFILE', 'View current authenticated profile', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000222', 'PROFILE_UPDATE', 'Update own profile', 'PROFILE', 'Update current authenticated profile', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000223', 'PROFILE_CHANGE_PASSWORD', 'Change own password', 'PROFILE', 'Change password of current authenticated account', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000224', 'PROFILE_AVATAR_UPLOAD', 'Upload own avatar', 'PROFILE', 'Upload avatar for current authenticated account', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- CUSTOMER_ADDRESS
    ('00000000-0000-0000-0000-000000000231', 'CUSTOMER_ADDRESS_VIEW', 'View customer addresses', 'CUSTOMER_ADDRESS', 'View customer address detail and list', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000232', 'CUSTOMER_ADDRESS_CREATE', 'Create customer addresses', 'CUSTOMER_ADDRESS', 'Create a customer address', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000233', 'CUSTOMER_ADDRESS_UPDATE', 'Update customer addresses', 'CUSTOMER_ADDRESS', 'Update a customer address', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000234', 'CUSTOMER_ADDRESS_DELETE', 'Delete customer addresses', 'CUSTOMER_ADDRESS', 'Delete a customer address', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000235', 'CUSTOMER_ADDRESS_SET_DEFAULT', 'Set default customer address', 'CUSTOMER_ADDRESS', 'Set a customer address as default', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- FILE
    ('00000000-0000-0000-0000-000000000241', 'FILE_PRIVATE_VIEW', 'View private files', 'FILE', 'Access private files proxied by backend', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- GEOCODING
    ('00000000-0000-0000-0000-000000000251', 'GEOCODING_SEARCH', 'Search geocoding', 'GEOCODING', 'Search addresses by text query', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000252', 'GEOCODING_REVERSE', 'Reverse geocoding', 'GEOCODING', 'Resolve coordinates to address', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000253', 'GEOCODING_STATUS', 'View geocoding status', 'GEOCODING', 'Check geocoding service availability', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- AUTHORIZATION
    ('00000000-0000-0000-0000-000000000261', 'ROLE_VIEW', 'View roles', 'AUTHORIZATION', 'View role list for authorization management', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000262', 'PERMISSION_VIEW', 'View permissions', 'AUTHORIZATION', 'View permission list for authorization management', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000263', 'ROLE_PERMISSION_VIEW', 'View role permissions', 'AUTHORIZATION', 'View role-permission matrix', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000264', 'ROLE_PERMISSION_UPDATE', 'Update role permissions', 'AUTHORIZATION', 'Update role-permission assignments', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- PRODUCT
    ('00000000-0000-0000-0000-000000000271', 'PRODUCT_VIEW', 'View products', 'PRODUCT', 'View product detail and product list', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000272', 'PRODUCT_CREATE', 'Create products', 'PRODUCT', 'Create new products', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000273', 'PRODUCT_UPDATE', 'Update products', 'PRODUCT', 'Update product information', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000274', 'PRODUCT_DELETE', 'Delete products', 'PRODUCT', 'Soft delete products', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- CATEGORY
    ('00000000-0000-0000-0000-000000000281', 'CATEGORY_VIEW', 'View categories', 'CATEGORY', 'View category detail and category list', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000282', 'CATEGORY_CREATE', 'Create categories', 'CATEGORY', 'Create new categories', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000283', 'CATEGORY_UPDATE', 'Update categories', 'CATEGORY', 'Update category information', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000284', 'CATEGORY_DELETE', 'Delete categories', 'CATEGORY', 'Soft delete categories', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- TOPPING
    ('00000000-0000-0000-0000-000000000291', 'TOPPING_VIEW', 'View toppings', 'TOPPING', 'View topping detail and topping list', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000292', 'TOPPING_CREATE', 'Create toppings', 'TOPPING', 'Create toppings and assign toppings to products', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000293', 'TOPPING_UPDATE', 'Update toppings', 'TOPPING', 'Update toppings and product topping assignments', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000294', 'TOPPING_DELETE', 'Delete toppings', 'TOPPING', 'Soft delete toppings and product topping assignments', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- VOUCHER
    ('00000000-0000-0000-0000-000000000295', 'VOUCHER_VIEW', 'View vouchers', 'VOUCHER', 'View voucher detail and voucher list', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000296', 'VOUCHER_CREATE', 'Create vouchers', 'VOUCHER', 'Create new vouchers', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000297', 'VOUCHER_UPDATE', 'Update vouchers', 'VOUCHER', 'Update voucher information and status', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000298', 'VOUCHER_DELETE', 'Delete vouchers', 'VOUCHER', 'Delete vouchers without usage history', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    module = VALUES(module),
    description = VALUES(description),
    status = VALUES(status),
    updated_at = NOW();

-- ============================================================
-- 2. Role -> Permission matrix for current modules
-- Roles from V10:
-- ADMIN    = 00000000-0000-0000-0000-000000000020
-- MANAGER  = 00000000-0000-0000-0000-000000000021
-- CUSTOMER = 00000000-0000-0000-0000-000000000022
-- DELIVERY = 00000000-0000-0000-0000-000000000023
-- ============================================================
INSERT INTO ia_role_permission (id, role_id, permission_id, status, created_at, created_by, updated_at, updated_by)
VALUES
    -- ADMIN: full access for current implemented modules
    ('00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000201', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000202', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000303', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000203', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000304', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000204', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000305', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000205', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000306', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000206', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000307', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000207', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000308', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000208', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000309', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000211', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000310', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000212', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000311', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000213', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000312', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000214', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000313', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000221', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000314', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000222', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000315', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000223', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000316', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000224', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000317', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000231', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000318', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000232', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000319', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000233', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000320', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000234', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000321', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000235', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000322', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000241', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000323', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000251', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000324', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000252', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000325', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000253', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- MANAGER: backoffice branch operations + account read + own utility modules
    ('00000000-0000-0000-0000-000000000326', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000201', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000327', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000206', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000328', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000211', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000329', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000212', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000330', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000213', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000331', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000214', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000332', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000221', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000333', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000222', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000334', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000223', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000335', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000224', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000336', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000241', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000337', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000251', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000338', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000252', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000339', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000253', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- CUSTOMER: self-service profile/address + utility modules
    ('00000000-0000-0000-0000-000000000340', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000221', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000341', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000222', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000342', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000223', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000343', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000224', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000344', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000231', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000345', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000232', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000346', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000233', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000347', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000234', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000348', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000235', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000349', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000241', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000350', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000251', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000351', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000252', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000352', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000253', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- DELIVERY: self-service utility set for current implemented modules
    ('00000000-0000-0000-0000-000000000353', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000221', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000354', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000222', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000355', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000223', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000356', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000224', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000357', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000241', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000358', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000251', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000359', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000252', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000360', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000253', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- ADMIN: authorization/product/category/topping management
    ('00000000-0000-0000-0000-000000000361', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000261', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000362', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000262', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000363', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000263', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000364', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000264', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000371', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000271', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000372', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000272', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000373', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000273', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000374', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000274', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000381', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000281', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000382', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000282', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000383', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000283', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000384', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000284', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000391', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000291', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000392', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000292', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000393', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000293', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000394', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000294', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- MANAGER: catalog view/update
    ('00000000-0000-0000-0000-000000000375', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000271', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000376', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000273', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000385', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000281', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000386', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000283', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000395', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000291', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000396', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000293', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- CUSTOMER: catalog view
    ('00000000-0000-0000-0000-000000000377', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000271', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000387', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000281', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000397', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000291', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- CUSTOMER: branch view for store browsing
    ('00000000-0000-0000-0000-000000000398', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000211', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- ADMIN: voucher management
    ('00000000-0000-0000-0000-000000000401', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000295', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000402', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000296', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000403', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000297', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-000000000404', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000298', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE
    status = VALUES(status),
    updated_at = NOW(),
    updated_by = VALUES(updated_by);

-- V12__evolve_chat_for_single_conversation_model.sql
ALTER TABLE ch_message
    ADD COLUMN sender_type VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER' AFTER sender_account_id;

UPDATE ch_message m
JOIN ch_room r ON r.id = m.room_id
SET m.sender_type = CASE
    WHEN m.sender_account_id = r.customer_account_id THEN 'CUSTOMER'
    ELSE 'STAFF'
END;

CREATE INDEX idx_ch_room_customer_branch_status ON ch_room (customer_account_id, branch_id, status);

-- V13__seed_order_permissions.sql
-- Pine Drink - Order permissions seed
-- Add ORDER module permissions and role-permission assignments

-- ============================================================
-- 1. Order Permissions
-- ============================================================
INSERT INTO ia_permission (id, code, name, module, description, status, created_at, created_by, updated_at, updated_by)
VALUES
    -- ORDER
    ('00000000-0000-0000-0000-0000000002a1', 'ORDER_CREATE', 'Create orders', 'ORDER', 'Create orders from cart', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002a2', 'ORDER_VIEW', 'View orders', 'ORDER', 'View order details and list', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002a3', 'ORDER_VIEW_OWN', 'View own orders', 'ORDER', 'View own order history', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002a4', 'ORDER_VIEW_BRANCH', 'View branch orders', 'ORDER', 'View orders for a specific branch', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002a5', 'ORDER_UPDATE_STATUS', 'Update order status', 'ORDER', 'Update order status (confirm, prepare, ready, etc)', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002a6', 'ORDER_CANCEL', 'Cancel orders', 'ORDER', 'Cancel own orders', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002a7', 'ORDER_CANCEL_ANY', 'Cancel any orders', 'ORDER', 'Cancel any order (admin)', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    module = VALUES(module),
    description = VALUES(description),
    status = VALUES(status),
    updated_at = NOW();

-- ============================================================
-- 2. Role -> Permission matrix for ORDER module
-- Roles:
-- ADMIN    = 00000000-0000-0000-0000-000000000020
-- MANAGER  = 00000000-0000-0000-0000-000000000021
-- CUSTOMER = 00000000-0000-0000-0000-000000000022
-- DELIVERY = 00000000-0000-0000-0000-000000000023
-- ============================================================
INSERT INTO ia_role_permission (id, role_id, permission_id, status, created_at, created_by, updated_at, updated_by)
VALUES
    -- ADMIN: full order access
    ('00000000-0000-0000-0000-0000000004a1', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a1', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a2', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a2', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a3', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a3', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a4', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a4', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a5', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a5', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a6', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a6', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a7', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002a7', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- MANAGER: create orders, view branch orders and update status
    ('00000000-0000-0000-0000-0000000004a8', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-0000000002a1', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004a9', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-0000000002a2', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004aa', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-0000000002a4', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004ab', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-0000000002a5', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- CUSTOMER: create orders, view own orders, cancel own orders
    ('00000000-0000-0000-0000-0000000004ac', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-0000000002a1', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004ad', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-0000000002a3', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004ae', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-0000000002a6', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- DELIVERY: view branch orders and update status
    ('00000000-0000-0000-0000-0000000004b0', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-0000000002a2', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004b1', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-0000000002a4', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004b2', '00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-0000000002a5', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE
    status = VALUES(status),
    updated_at = NOW(),
    updated_by = VALUES(updated_by);

-- V14__seed_product_catalog_report_test_data.sql
-- Seed 2,000 products for testing PRODUCT_CATALOG report performance.
-- Uses INSERT IGNORE so local dev databases that already contain these codes do not fail.

CREATE TEMPORARY TABLE tmp_seed_numbers (
    n INT NOT NULL PRIMARY KEY
);

INSERT INTO tmp_seed_numbers (n)
SELECT d1.n + d2.n * 10 + d3.n * 100 + d4.n * 1000 + 1 AS n
FROM (
    SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
    UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
) d1
CROSS JOIN (
    SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
    UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
) d2
CROSS JOIN (
    SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
    UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
) d3
CROSS JOIN (
    SELECT 0 n UNION ALL SELECT 1
) d4
WHERE d1.n + d2.n * 10 + d3.n * 100 + d4.n * 1000 + 1 <= 2000;

INSERT IGNORE INTO pr_category (
    id,
    code,
    name,
    description,
    display_order,
    status,
    created_at,
    updated_at
)
VALUES
    ('10000000-0000-0000-0000-000000000001', 'TEST_CAT_TEA', 'Test Tea', 'Report test category', 101, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000002', 'TEST_CAT_COFFEE', 'Test Coffee', 'Report test category', 102, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000003', 'TEST_CAT_MILK_TEA', 'Test Milk Tea', 'Report test category', 103, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000004', 'TEST_CAT_SMOOTHIE', 'Test Smoothie', 'Report test category', 104, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000005', 'TEST_CAT_JUICE', 'Test Juice', 'Report test category', 105, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000006', 'TEST_CAT_SODA', 'Test Soda', 'Report test category', 106, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000007', 'TEST_CAT_YOGURT', 'Test Yogurt', 'Report test category', 107, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000008', 'TEST_CAT_TOPPING_DRINK', 'Test Topping Drink', 'Report test category', 108, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000009', 'TEST_CAT_SEASONAL', 'Test Seasonal', 'Report test category', 109, 'ACTIVE', NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000010', 'TEST_CAT_SIGNATURE', 'Test Signature', 'Report test category', 110, 'ACTIVE', NOW(), NOW());

INSERT IGNORE INTO pr_product (
    id,
    category_id,
    code,
    name,
    description,
    image_url,
    base_price,
    preparation_minutes,
    is_featured,
    is_best_seller,
    available_ice_levels,
    available_sugar_levels,
    status,
    created_at,
    updated_at
)
SELECT
    UUID(),
    CONCAT('10000000-0000-0000-0000-0000000000', LPAD(((n - 1) MOD 10) + 1, 2, '0')),
    CONCAT('TEST-PROD-', LPAD(n, 4, '0')),
    CONCAT('Test Product ', LPAD(n, 4, '0')),
    'Generated product for report performance testing',
    NULL,
    15000 + ((n MOD 40) * 1000),
    5 + (n MOD 16),
    FALSE,
    FALSE,
    '0,30,50,70,100',
    '0,30,50,70,100',
    'INACTIVE',
    NOW(),
    NOW()
FROM tmp_seed_numbers;

INSERT IGNORE INTO pr_product_variant (
    id,
    product_id,
    variant_code,
    variant_name,
    size_label,
    price_delta,
    display_order,
    status,
    created_at,
    updated_at
)
SELECT
    UUID(),
    p.id,
    v.variant_code,
    v.variant_name,
    v.size_label,
    v.price_delta,
    v.display_order,
    'ACTIVE',
    NOW(),
    NOW()
FROM pr_product p
JOIN tmp_seed_numbers n ON p.code = CONCAT('TEST-PROD-', LPAD(n.n, 4, '0'))
JOIN (
    SELECT 'S' AS variant_code, 'Small' AS variant_name, 'S' AS size_label, 0 AS price_delta, 1 AS display_order
    UNION ALL SELECT 'M', 'Medium', 'M', 5000, 2
    UNION ALL SELECT 'L', 'Large', 'L', 10000, 3
) v;

UPDATE pr_product
SET status = 'INACTIVE',
    is_featured = FALSE,
    is_best_seller = FALSE,
    updated_at = NOW()
WHERE code LIKE 'TEST-PROD-%';

UPDATE pr_category
SET status = 'INACTIVE',
    updated_at = NOW()
WHERE code LIKE 'TEST_CAT_%';

DROP TEMPORARY TABLE tmp_seed_numbers;

-- V15__seed_report_permissions.sql
-- Pine Drink - Report permissions seed
-- Restrict report export features to ADMIN and MANAGER roles.

-- ============================================================
-- 1. Report Permissions
-- ============================================================
INSERT INTO ia_permission (id, code, name, module, description, status, created_at, created_by, updated_at, updated_by)
VALUES
    ('00000000-0000-0000-0000-0000000002b1', 'REPORT_CREATE', 'Create reports', 'REPORT', 'Create report export jobs', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000002b2', 'REPORT_VIEW', 'View reports', 'REPORT', 'View report export jobs and download generated reports', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    module = VALUES(module),
    description = VALUES(description),
    status = VALUES(status),
    updated_at = NOW();

-- ============================================================
-- 2. Role -> Permission matrix for REPORT module
-- Roles:
-- ADMIN   = 00000000-0000-0000-0000-000000000020
-- MANAGER = 00000000-0000-0000-0000-000000000021
-- ============================================================
INSERT INTO ia_role_permission (id, role_id, permission_id, status, created_at, created_by, updated_at, updated_by)
VALUES
    -- ADMIN: full report access
    ('00000000-0000-0000-0000-0000000004c1', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002b1', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004c2', '00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-0000000002b2', 'ACTIVE', NOW(), NULL, NOW(), NULL),

    -- MANAGER: report access for review/demo phase
    ('00000000-0000-0000-0000-0000000004c3', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-0000000002b1', 'ACTIVE', NOW(), NULL, NOW(), NULL),
    ('00000000-0000-0000-0000-0000000004c4', '00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-0000000002b2', 'ACTIVE', NOW(), NULL, NOW(), NULL)
ON DUPLICATE KEY UPDATE
    status = VALUES(status),
    updated_at = NOW(),
    updated_by = VALUES(updated_by);

-- V16__create_dashboard_procedures.sql
-- Pine Drink - Stored procedure phân tích dashboard
--
-- Mục đích:
--   Cung cấp dữ liệu tổng hợp gọn nhẹ cho dashboard quản trị.
--   Spring Boot gọi các procedure này qua DashboardRepositoryImpl bằng native query của EntityManager.
--
-- Quy tắc ngày:
--   p_from_date được tính bao gồm.
--   p_to_date được tính bao gồm bằng cách đổi điều kiện thành: created_at < p_to_date + 1 ngày.
--
-- Quy tắc chi nhánh:
--   p_branch_id = NULL nghĩa là xem dashboard toàn hệ thống.
--   p_branch_id có giá trị nghĩa là dashboard chỉ lấy dữ liệu của một chi nhánh.
--
-- Quy tắc doanh thu:
--   Doanh thu và giá trị đơn trung bình chỉ tính từ đơn COMPLETED.
--   Đơn CANCELLED chỉ được đếm riêng, không cộng vào doanh thu.

DROP PROCEDURE IF EXISTS sp_dashboard_overview;
DROP PROCEDURE IF EXISTS sp_dashboard_revenue_trend;
DROP PROCEDURE IF EXISTS sp_dashboard_order_status;
DROP PROCEDURE IF EXISTS sp_dashboard_top_products;
DROP PROCEDURE IF EXISTS sp_dashboard_branch_performance;

CREATE PROCEDURE sp_dashboard_overview(
    IN p_from_date DATE,
    IN p_to_date DATE,
    IN p_branch_id CHAR(36)
)
BEGIN
    -- Trả dữ liệu cho các thẻ KPI:
    --   totalRevenue: tổng total_amount của đơn đã hoàn tất.
    --   completedOrders: số lượng đơn đã hoàn tất.
    --   cancelledOrders: số lượng đơn đã hủy.
    --   averageOrderValue: doanh thu đã hoàn tất chia cho số đơn đã hoàn tất.
    --   newCustomers: khách có đơn đầu tiên nằm trong khoảng ngày đã chọn.
    SELECT
        COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END), 0) AS totalRevenue,
        COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completedOrders,
        COALESCE(SUM(CASE WHEN o.status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelledOrders,
        COALESCE(
            SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END)
                / NULLIF(SUM(CASE WHEN o.status = 'COMPLETED' THEN 1 ELSE 0 END), 0),
            0
        ) AS averageOrderValue,
        COALESCE((
            SELECT COUNT(DISTINCT first_orders.customer_id)
            FROM (
                SELECT customer_id, MIN(created_at) AS first_order_at
                FROM od_order
                WHERE customer_id IS NOT NULL
                    AND (p_branch_id IS NULL OR branch_id = p_branch_id)
                GROUP BY customer_id
            ) first_orders
            WHERE first_orders.first_order_at >= p_from_date
                AND first_orders.first_order_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
        ), 0) AS newCustomers
    FROM od_order o
    WHERE o.created_at >= p_from_date
        AND o.created_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id);
END;

CREATE PROCEDURE sp_dashboard_revenue_trend(
    IN p_from_date DATE,
    IN p_to_date DATE,
    IN p_branch_id CHAR(36)
)
BEGIN
    -- Trả một dòng cho mỗi ngày để vẽ biểu đồ đường.
    -- Chỉ tính đơn COMPLETED vì biểu đồ này thể hiện doanh thu thực nhận.
    SELECT
        DATE(o.created_at) AS revenueDate,
        COALESCE(SUM(o.total_amount), 0) AS revenue,
        COUNT(*) AS orders,
        COALESCE(SUM(o.total_amount) / NULLIF(COUNT(*), 0), 0) AS averageOrderValue
    FROM od_order o
    WHERE o.status = 'COMPLETED'
        AND o.created_at >= p_from_date
        AND o.created_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id)
    GROUP BY DATE(o.created_at)
    ORDER BY revenueDate ASC;
END;

CREATE PROCEDURE sp_dashboard_order_status(
    IN p_from_date DATE,
    IN p_to_date DATE,
    IN p_branch_id CHAR(36)
)
BEGIN
    -- Trả số lượng đơn theo từng trạng thái xử lý.
    -- Dùng cho biểu đồ phân bố trạng thái và theo dõi tồn đọng vận hành.
    SELECT
        o.status AS orderStatus,
        COUNT(*) AS orderCount
    FROM od_order o
    WHERE o.created_at >= p_from_date
        AND o.created_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id)
    GROUP BY o.status
    ORDER BY FIELD(o.status, 'PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'DELIVERING', 'COMPLETED', 'CANCELLED', 'REJECTED');
END;

CREATE PROCEDURE sp_dashboard_top_products(
    IN p_from_date DATE,
    IN p_to_date DATE,
    IN p_branch_id CHAR(36),
    IN p_limit INT
)
BEGIN
    -- Trả danh sách sản phẩm bán chạy theo số lượng, sau đó theo doanh thu.
    -- Dùng dữ liệu snapshot trong od_order_item để tránh join bảng sản phẩm khi không cần thiết.
    SELECT
        oi.product_id AS productId,
        oi.product_name AS productName,
        COALESCE(SUM(oi.quantity), 0) AS quantitySold,
        COALESCE(SUM(oi.total_price), 0) AS revenue
    FROM od_order_item oi
    JOIN od_order o ON o.id = oi.order_id
    WHERE o.status = 'COMPLETED'
        AND o.created_at >= p_from_date
        AND o.created_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id)
    GROUP BY oi.product_id, oi.product_name
    ORDER BY quantitySold DESC, revenue DESC
    LIMIT p_limit;
END;

CREATE PROCEDURE sp_dashboard_branch_performance(
    IN p_from_date DATE,
    IN p_to_date DATE
)
BEGIN
    -- Trả chỉ số so sánh hiệu suất giữa các chi nhánh.
    -- Bao gồm cả chi nhánh chưa có đơn nhờ LEFT JOIN, giúp dashboard hiển thị giá trị 0.
    SELECT
        b.id AS branchId,
        b.name AS branchName,
        COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END), 0) AS revenue,
        COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completedOrders,
        COALESCE(SUM(CASE WHEN o.status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelledOrders,
        COALESCE(
            SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END)
                / NULLIF(SUM(CASE WHEN o.status = 'COMPLETED' THEN 1 ELSE 0 END), 0),
            0
        ) AS averageOrderValue
    FROM ce_branch b
    LEFT JOIN od_order o ON o.branch_id = b.id
        AND o.created_at >= p_from_date
        AND o.created_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
    GROUP BY b.id, b.name
    ORDER BY revenue DESC, completedOrders DESC, b.name ASC;
END;

-- Index hỗ trợ lọc và join cho các truy vấn tổng hợp dashboard.
CREATE INDEX idx_od_order_status_created_branch ON od_order(status, created_at, branch_id);
CREATE INDEX idx_od_item_order_product ON od_order_item(order_id, product_id);
CREATE INDEX idx_cu_customer_created ON cu_customer_profile(created_at);

-- V17__create_attendance_payroll.sql
CREATE TABLE hr_employee (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    account_id CHAR(36) NOT NULL,
    external_code VARCHAR(50) NOT NULL,
    CONSTRAINT fk_hr_employee_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    CONSTRAINT fk_hr_employee_account FOREIGN KEY (account_id) REFERENCES ia_account(id),
    UNIQUE KEY uk_hr_employee_account (branch_id, account_id),
    UNIQUE KEY uk_hr_employee_code (branch_id, external_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_employee_rate (
    employee_id CHAR(36) NOT NULL,
    effective_month DATE NOT NULL,
    hourly_rate DECIMAL(12,0) NOT NULL,
    PRIMARY KEY (employee_id, effective_month),
    CONSTRAINT fk_hr_rate_employee FOREIGN KEY (employee_id) REFERENCES hr_employee(id),
    CHECK (hourly_rate > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_shift (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    external_code VARCHAR(50) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    CONSTRAINT fk_hr_shift_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    UNIQUE KEY uk_hr_shift_code (branch_id, code),
    UNIQUE KEY uk_hr_shift_external (branch_id, external_code),
    CHECK (end_time > start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_attendance_period (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    period_month DATE NOT NULL,
    status VARCHAR(12) NOT NULL DEFAULT 'OPEN',
    closed_at DATETIME NULL,
    closed_by CHAR(36) NULL,
    CONSTRAINT fk_hr_period_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    UNIQUE KEY uk_hr_period_month (branch_id, period_month),
    CHECK (status IN ('OPEN', 'CLOSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_attendance_entry (
    id CHAR(36) PRIMARY KEY,
    period_id CHAR(36) NOT NULL,
    employee_id CHAR(36) NOT NULL,
    shift_id CHAR(36) NOT NULL,
    work_date DATE NOT NULL,
    in_time TIME NULL,
    out_time TIME NULL,
    break_minutes SMALLINT NOT NULL,
    work_minutes SMALLINT NOT NULL,
    status VARCHAR(12) NOT NULL,
    source VARCHAR(12) NOT NULL,
    correction_reason VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NOT NULL,
    updated_at DATETIME NULL,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_hr_entry_period FOREIGN KEY (period_id) REFERENCES hr_attendance_period(id),
    CONSTRAINT fk_hr_entry_employee FOREIGN KEY (employee_id) REFERENCES hr_employee(id),
    CONSTRAINT fk_hr_entry_shift FOREIGN KEY (shift_id) REFERENCES hr_shift(id),
    UNIQUE KEY uk_hr_entry_shift (period_id, employee_id, work_date, shift_id),
    CHECK (status IN ('WORKED', 'ABSENT')),
    CHECK (source IN ('EXCEL', 'MANUAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_payroll (
    id CHAR(36) PRIMARY KEY,
    period_id CHAR(36) NOT NULL,
    status VARCHAR(12) NOT NULL DEFAULT 'DRAFT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NOT NULL,
    confirmed_at DATETIME NULL,
    confirmed_by CHAR(36) NULL,
    CONSTRAINT fk_hr_payroll_period FOREIGN KEY (period_id) REFERENCES hr_attendance_period(id),
    UNIQUE KEY uk_hr_payroll_period (period_id),
    CHECK (status IN ('DRAFT', 'CONFIRMED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_payroll_line (
    id CHAR(36) PRIMARY KEY,
    payroll_id CHAR(36) NOT NULL,
    employee_id CHAR(36) NOT NULL,
    employee_name VARCHAR(150) NOT NULL,
    employee_code VARCHAR(50) NOT NULL,
    work_minutes INT NOT NULL,
    hourly_rate DECIMAL(12,0) NOT NULL,
    work_amount DECIMAL(18,0) NOT NULL,
    allowance DECIMAL(12,0) NOT NULL DEFAULT 0,
    CONSTRAINT fk_hr_payroll_line_header FOREIGN KEY (payroll_id) REFERENCES hr_payroll(id),
    CONSTRAINT fk_hr_payroll_line_employee FOREIGN KEY (employee_id) REFERENCES hr_employee(id),
    UNIQUE KEY uk_hr_payroll_line_employee (payroll_id, employee_id),
    CHECK (allowance >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO ia_permission (id, code, name, module, description, status)
VALUES
    (UUID(), 'ATTENDANCE_VIEW', 'View attendance', 'ATTENDANCE', 'View shifts and attendance periods', 'ACTIVE'),
    (UUID(), 'ATTENDANCE_MANAGE', 'Manage attendance', 'ATTENDANCE', 'Configure shifts, import attendance, and close periods', 'ACTIVE'),
    (UUID(), 'PAYROLL_VIEW', 'View payroll', 'PAYROLL', 'View pay rates and monthly payrolls', 'ACTIVE'),
    (UUID(), 'PAYROLL_MANAGE', 'Manage payroll', 'PAYROLL', 'Set pay rates, generate and confirm payrolls', 'ACTIVE');

INSERT INTO ia_role_permission (id, role_id, permission_id, status)
SELECT UUID(), r.id, p.id, 'ACTIVE'
FROM ia_role r CROSS JOIN ia_permission p
WHERE (r.code = 'ADMIN' AND p.code IN ('ATTENDANCE_VIEW', 'ATTENDANCE_MANAGE', 'PAYROLL_VIEW', 'PAYROLL_MANAGE'))
   OR (r.code = 'MANAGER' AND p.code IN ('ATTENDANCE_VIEW', 'ATTENDANCE_MANAGE'));

-- V18__configure_attendance_modes.sql
CREATE TABLE hr_attendance_symbol (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    session_units DECIMAL(3,2) NOT NULL,
    paid_percent SMALLINT NOT NULL,
    worked BIT NOT NULL,
    active BIT NOT NULL,
    CONSTRAINT fk_hr_symbol_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    UNIQUE KEY uk_hr_symbol_code (branch_id, code),
    CHECK (session_units IN (0.50, 1.00)),
    CHECK (paid_percent BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE hr_shift
    ADD COLUMN standard_break_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN grace_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_threshold_minutes SMALLINT NULL,
    ADD COLUMN overtime_percent SMALLINT NOT NULL DEFAULT 150;

ALTER TABLE hr_attendance_entry
    ADD COLUMN mode VARCHAR(12) NOT NULL DEFAULT 'HOUR',
    ADD COLUMN symbol_code VARCHAR(20) NULL,
    ADD COLUMN symbol_name VARCHAR(100) NULL,
    ADD COLUMN session_units DECIMAL(3,2) NOT NULL DEFAULT 0,
    ADD COLUMN paid_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN late_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN early_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_percent SMALLINT NOT NULL DEFAULT 100,
    ADD CONSTRAINT ck_hr_entry_mode CHECK (mode IN ('HOUR', 'SESSION'));

UPDATE hr_attendance_entry SET paid_minutes = work_minutes;

ALTER TABLE hr_payroll_line
    ADD COLUMN paid_minutes INT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_minutes INT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_amount DECIMAL(18,0) NOT NULL DEFAULT 0;

UPDATE hr_payroll_line SET paid_minutes = work_minutes;

-- V19__repair_minio_image_urls.sql
SET @minio_image_base_url = TRIM(TRAILING '/' FROM
    COALESCE(NULLIF(TRIM('${minioPublicUrl}'), ''), '${minioEndpoint}'));

UPDATE pr_product
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, 5))
WHERE image_url LIKE 'null/pine-drink-public/products/%';

UPDATE pr_category
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, 5))
WHERE image_url LIKE 'null/pine-drink-public/categories/%';

UPDATE pr_topping
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, 5))
WHERE image_url LIKE 'null/pine-drink-public/toppings/%';

UPDATE ia_account
SET avatar_url = CONCAT(@minio_image_base_url, SUBSTRING(avatar_url, 5))
WHERE avatar_url LIKE 'null/pine-drink-public/avatars/%';

-- V20__move_local_minio_image_urls.sql
SET @minio_image_base_url = TRIM(TRAILING '/' FROM
    COALESCE(NULLIF(TRIM('${minioPublicUrl}'), ''), '${minioEndpoint}'));

UPDATE pr_product
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, LOCATE('/', image_url, 8)))
WHERE image_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/products/';

UPDATE pr_category
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, LOCATE('/', image_url, 8)))
WHERE image_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/categories/';

UPDATE pr_topping
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, LOCATE('/', image_url, 8)))
WHERE image_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/toppings/';

UPDATE ia_account
SET avatar_url = CONCAT(@minio_image_base_url, SUBSTRING(avatar_url, LOCATE('/', avatar_url, 8)))
WHERE avatar_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/avatars/';
