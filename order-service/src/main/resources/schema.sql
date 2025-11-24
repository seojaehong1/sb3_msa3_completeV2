CREATE TABLE IF NOT EXISTS ORDERS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100) NOT NULL,
    total_price INT NOT NULL DEFAULT 0,
    order_date TIMESTAMP NOT NULL,
    expected_completion_time TIMESTAMP NOT NULL,
    total_preparation_time INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    completed_at TIMESTAMP,
    memo VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS ORDER_ITEMS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    menu_name VARCHAR(100) NOT NULL,
    menu_code VARCHAR(20),
    price INT NOT NULL,
    quantity INT NOT NULL,
    preparation_time INT NOT NULL,
    temperature VARCHAR(10),
    options VARCHAR(200),
    FOREIGN KEY (order_id) REFERENCES ORDERS(id) ON DELETE CASCADE
); 