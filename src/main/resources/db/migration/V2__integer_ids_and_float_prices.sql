-- Asigna IDs enteros antes de sustituir las claves UUID históricas.
ALTER TABLE users ADD COLUMN id_int INTEGER;
ALTER TABLE categories ADD COLUMN id_int INTEGER;
ALTER TABLE products ADD COLUMN id_int INTEGER;
ALTER TABLE cart_items ADD COLUMN id_int INTEGER;
ALTER TABLE orders ADD COLUMN id_int INTEGER;
ALTER TABLE order_items ADD COLUMN id_int INTEGER;

WITH numbered AS (SELECT id, row_number() OVER (ORDER BY id)::INTEGER AS new_id FROM users)
UPDATE users AS target SET id_int = numbered.new_id FROM numbered WHERE target.id = numbered.id;
WITH numbered AS (SELECT id, row_number() OVER (ORDER BY id)::INTEGER AS new_id FROM categories)
UPDATE categories AS target SET id_int = numbered.new_id FROM numbered WHERE target.id = numbered.id;
WITH numbered AS (SELECT id, row_number() OVER (ORDER BY id)::INTEGER AS new_id FROM products)
UPDATE products AS target SET id_int = numbered.new_id FROM numbered WHERE target.id = numbered.id;
WITH numbered AS (SELECT id, row_number() OVER (ORDER BY id)::INTEGER AS new_id FROM cart_items)
UPDATE cart_items AS target SET id_int = numbered.new_id FROM numbered WHERE target.id = numbered.id;
WITH numbered AS (SELECT id, row_number() OVER (ORDER BY id)::INTEGER AS new_id FROM orders)
UPDATE orders AS target SET id_int = numbered.new_id FROM numbered WHERE target.id = numbered.id;
WITH numbered AS (SELECT id, row_number() OVER (ORDER BY id)::INTEGER AS new_id FROM order_items)
UPDATE order_items AS target SET id_int = numbered.new_id FROM numbered WHERE target.id = numbered.id;

ALTER TABLE user_roles ADD COLUMN user_id_int INTEGER;
ALTER TABLE products ADD COLUMN category_id_int INTEGER;
ALTER TABLE cart_items ADD COLUMN user_id_int INTEGER;
ALTER TABLE cart_items ADD COLUMN product_id_int INTEGER;
ALTER TABLE orders ADD COLUMN user_id_int INTEGER;
ALTER TABLE order_items ADD COLUMN order_id_int INTEGER;
ALTER TABLE order_items ADD COLUMN product_id_int INTEGER;

UPDATE user_roles AS target SET user_id_int = parent.id_int FROM users AS parent WHERE target.user_id = parent.id;
UPDATE products AS target SET category_id_int = parent.id_int FROM categories AS parent WHERE target.category_id = parent.id;
UPDATE cart_items AS target SET user_id_int = parent.id_int FROM users AS parent WHERE target.user_id = parent.id;
UPDATE cart_items AS target SET product_id_int = parent.id_int FROM products AS parent WHERE target.product_id = parent.id;
UPDATE orders AS target SET user_id_int = parent.id_int FROM users AS parent WHERE target.user_id = parent.id;
UPDATE order_items AS target SET order_id_int = parent.id_int FROM orders AS parent WHERE target.order_id = parent.id;
UPDATE order_items AS target SET product_id_int = parent.id_int FROM products AS parent WHERE target.product_id = parent.id;

ALTER TABLE user_roles DROP CONSTRAINT user_roles_pkey;
ALTER TABLE user_roles DROP CONSTRAINT user_roles_user_id_fkey;
ALTER TABLE user_roles DROP CONSTRAINT user_roles_role_id_fkey;
ALTER TABLE products DROP CONSTRAINT products_category_id_fkey;
ALTER TABLE cart_items DROP CONSTRAINT cart_items_user_id_fkey;
ALTER TABLE cart_items DROP CONSTRAINT cart_items_product_id_fkey;
ALTER TABLE cart_items DROP CONSTRAINT cart_items_user_id_product_id_key;
ALTER TABLE orders DROP CONSTRAINT orders_user_id_fkey;
ALTER TABLE order_items DROP CONSTRAINT order_items_order_id_fkey;
ALTER TABLE order_items DROP CONSTRAINT order_items_product_id_fkey;

ALTER TABLE users DROP CONSTRAINT users_pkey;
ALTER TABLE categories DROP CONSTRAINT categories_pkey;
ALTER TABLE products DROP CONSTRAINT products_pkey;
ALTER TABLE cart_items DROP CONSTRAINT cart_items_pkey;
ALTER TABLE orders DROP CONSTRAINT orders_pkey;
ALTER TABLE order_items DROP CONSTRAINT order_items_pkey;

ALTER TABLE users DROP COLUMN id;
ALTER TABLE users RENAME COLUMN id_int TO id;
ALTER TABLE categories DROP COLUMN id;
ALTER TABLE categories RENAME COLUMN id_int TO id;
ALTER TABLE products DROP COLUMN id;
ALTER TABLE products RENAME COLUMN id_int TO id;
ALTER TABLE cart_items DROP COLUMN id;
ALTER TABLE cart_items RENAME COLUMN id_int TO id;
ALTER TABLE orders DROP COLUMN id;
ALTER TABLE orders RENAME COLUMN id_int TO id;
ALTER TABLE order_items DROP COLUMN id;
ALTER TABLE order_items RENAME COLUMN id_int TO id;

ALTER TABLE user_roles DROP COLUMN user_id;
ALTER TABLE user_roles RENAME COLUMN user_id_int TO user_id;
ALTER TABLE products DROP COLUMN category_id;
ALTER TABLE products RENAME COLUMN category_id_int TO category_id;
ALTER TABLE cart_items DROP COLUMN user_id;
ALTER TABLE cart_items RENAME COLUMN user_id_int TO user_id;
ALTER TABLE cart_items DROP COLUMN product_id;
ALTER TABLE cart_items RENAME COLUMN product_id_int TO product_id;
ALTER TABLE orders DROP COLUMN user_id;
ALTER TABLE orders RENAME COLUMN user_id_int TO user_id;
ALTER TABLE order_items DROP COLUMN order_id;
ALTER TABLE order_items RENAME COLUMN order_id_int TO order_id;
ALTER TABLE order_items DROP COLUMN product_id;
ALTER TABLE order_items RENAME COLUMN product_id_int TO product_id;

ALTER TABLE roles ALTER COLUMN id TYPE INTEGER USING id::INTEGER;
ALTER TABLE user_roles ALTER COLUMN role_id TYPE INTEGER USING role_id::INTEGER;

ALTER TABLE users ALTER COLUMN id SET NOT NULL;
ALTER TABLE categories ALTER COLUMN id SET NOT NULL;
ALTER TABLE products ALTER COLUMN id SET NOT NULL;
ALTER TABLE cart_items ALTER COLUMN id SET NOT NULL;
ALTER TABLE orders ALTER COLUMN id SET NOT NULL;
ALTER TABLE order_items ALTER COLUMN id SET NOT NULL;
ALTER TABLE user_roles ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE products ALTER COLUMN category_id SET NOT NULL;
ALTER TABLE cart_items ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE cart_items ALTER COLUMN product_id SET NOT NULL;
ALTER TABLE orders ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE order_items ALTER COLUMN order_id SET NOT NULL;
ALTER TABLE order_items ALTER COLUMN product_id SET NOT NULL;

ALTER TABLE users ADD PRIMARY KEY (id);
ALTER TABLE categories ADD PRIMARY KEY (id);
ALTER TABLE products ADD PRIMARY KEY (id);
ALTER TABLE cart_items ADD PRIMARY KEY (id);
ALTER TABLE orders ADD PRIMARY KEY (id);
ALTER TABLE order_items ADD PRIMARY KEY (id);
ALTER TABLE user_roles ADD PRIMARY KEY (user_id, role_id);

ALTER TABLE user_roles ADD FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE user_roles ADD FOREIGN KEY (role_id) REFERENCES roles(id);
ALTER TABLE products ADD FOREIGN KEY (category_id) REFERENCES categories(id);
ALTER TABLE cart_items ADD FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE cart_items ADD FOREIGN KEY (product_id) REFERENCES products(id);
ALTER TABLE orders ADD FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE order_items ADD FOREIGN KEY (order_id) REFERENCES orders(id);
ALTER TABLE order_items ADD FOREIGN KEY (product_id) REFERENCES products(id);
ALTER TABLE cart_items ADD UNIQUE (user_id, product_id);

ALTER TABLE users ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
ALTER TABLE categories ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
ALTER TABLE products ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
ALTER TABLE cart_items ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
ALTER TABLE orders ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
ALTER TABLE order_items ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;

SELECT setval(pg_get_serial_sequence('users', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM users), 0), 1), EXISTS(SELECT 1 FROM users));
SELECT setval(pg_get_serial_sequence('categories', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM categories), 0), 1), EXISTS(SELECT 1 FROM categories));
SELECT setval(pg_get_serial_sequence('products', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM products), 0), 1), EXISTS(SELECT 1 FROM products));
SELECT setval(pg_get_serial_sequence('cart_items', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM cart_items), 0), 1), EXISTS(SELECT 1 FROM cart_items));
SELECT setval(pg_get_serial_sequence('orders', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM orders), 0), 1), EXISTS(SELECT 1 FROM orders));
SELECT setval(pg_get_serial_sequence('order_items', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM order_items), 0), 1), EXISTS(SELECT 1 FROM order_items));

ALTER TABLE products ALTER COLUMN price TYPE REAL USING price::REAL;
ALTER TABLE orders ALTER COLUMN total TYPE REAL USING total::REAL;
ALTER TABLE order_items ALTER COLUMN unit_price TYPE REAL USING unit_price::REAL;
ALTER TABLE order_items ALTER COLUMN subtotal TYPE REAL USING subtotal::REAL;

CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_orders_user_created ON orders(user_id, created_at DESC);
