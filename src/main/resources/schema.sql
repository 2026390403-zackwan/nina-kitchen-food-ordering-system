CREATE TABLE IF NOT EXISTS users (
    user_id       SERIAL PRIMARY KEY,
    user_email    VARCHAR(255) NOT NULL UNIQUE,
    user_name     VARCHAR(100) NOT NULL,
    user_phone    VARCHAR(30),
    user_role     VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER' CHECK (user_role IN ('CUSTOMER','ADMIN')),
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS address (
    address_id  SERIAL PRIMARY KEY,
    user_id     INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    country     VARCHAR(100) NOT NULL,
    street      VARCHAR(255) NOT NULL,
    city        VARCHAR(100) NOT NULL,
    state       VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS category (
    category_id   SERIAL PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS product (
    product_id          SERIAL PRIMARY KEY,
    category_id         INT NOT NULL REFERENCES category(category_id),
    product_name        VARCHAR(150) NOT NULL,
    product_description TEXT,
    stock_quantity      INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    availability_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' CHECK (availability_status IN ('AVAILABLE','UNAVAILABLE')),
    current_unit_price  NUMERIC(10,2) NOT NULL CHECK (current_unit_price >= 0)
);

CREATE TABLE IF NOT EXISTS orders (
    order_id     SERIAL PRIMARY KEY,
    user_id      INT NOT NULL REFERENCES users(user_id),
    address_id   INT NOT NULL REFERENCES address(address_id),
    order_date   DATE NOT NULL,
    order_time   TIME NOT NULL,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                 CHECK (order_status IN ('PENDING','CONFIRMED','PREPARING','COMPLETED','CANCELLED')),
    total_amount NUMERIC(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS payment (
    payment_id     SERIAL PRIMARY KEY,
    order_id       INT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    payment_date   DATE NOT NULL,
    payment_time   TIME NOT NULL,
    payment_method VARCHAR(30) NOT NULL CHECK (payment_method IN ('CASH','CARD','ONLINE_BANKING','EWALLET')),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (payment_status IN ('PENDING','PAID','FAILED','REFUNDED'))
);

CREATE TABLE IF NOT EXISTS order_item (
    order_item_id       SERIAL PRIMARY KEY,
    order_id            INT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    product_id          INT NOT NULL REFERENCES product(product_id),
    order_quantity      INT NOT NULL CHECK (order_quantity > 0),
    unit_price_at_order NUMERIC(10,2) NOT NULL CHECK (unit_price_at_order >= 0)
);

CREATE INDEX IF NOT EXISTS idx_address_user  ON address(user_id);
CREATE INDEX IF NOT EXISTS idx_product_cat   ON product(category_id);
CREATE INDEX IF NOT EXISTS idx_orders_user   ON orders(user_id);
CREATE INDEX IF NOT EXISTS idx_payment_order ON payment(order_id);
CREATE INDEX IF NOT EXISTS idx_item_order    ON order_item(order_id);
