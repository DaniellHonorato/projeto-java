CREATE DATABASE IF NOT EXISTS energeticos_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE energeticos_db;

CREATE TABLE IF NOT EXISTS energeticos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo ENUM('PADRAO', 'ZERO') NOT NULL,
    marca VARCHAR(100) NOT NULL,
    sabor VARCHAR(100) NOT NULL,
    volume_ml INT NOT NULL,
    cafeina_mg DECIMAL(6, 2) NOT NULL,
    preco DECIMAL(10, 2) NOT NULL,
    tipo_adocante VARCHAR(100) NULL,
    calorias_por_lata INT NULL
);

INSERT INTO energeticos
    (tipo, marca, sabor, volume_ml, cafeina_mg, preco, tipo_adocante, calorias_por_lata)
VALUES
    ('PADRAO', 'Baly', 'Melancia', 473, 151.00, 7.49, NULL, NULL),
    ('ZERO', 'Baly', 'Tropical Zero', 473, 151.00, 7.99, 'Sucralose', 0),
    ('PADRAO', 'Dane-se', 'Tradicional', 473, 150.00, 8.90, NULL, NULL),
    ('ZERO', 'Dane-se', 'Melancia Zero', 473, 150.00, 9.20, 'Sucralose', 0),
    ('PADRAO', 'Monster', 'Original', 473, 160.00, 10.50, NULL, NULL),
    ('ZERO', 'Monster', 'Ultra White', 473, 140.00, 10.90, 'Sucralose e Eritritol', 10),
    ('PADRAO', 'RedBull', 'Traditional', 250, 80.00, 9.90, NULL, NULL),
    ('ZERO', 'RedBull', 'Sugarfree', 250, 80.00, 9.90, 'Aspartame e Acessulfame-K', 5);
