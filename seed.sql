-- ============================================================
-- Seed de datos de prueba - Electronics Shop
-- Uso: sqlite3 target/electronics_shop.db < seed.sql
-- ============================================================

PRAGMA foreign_keys = OFF;

DELETE FROM sale_items;
DELETE FROM quotation_items;
DELETE FROM sales;
DELETE FROM quotations;
DELETE FROM components;
DELETE FROM sqlite_sequence WHERE name IN ('components','quotations','quotation_items','sales','sale_items');

PRAGMA foreign_keys = ON;

-- ============================================================
-- COMPONENTES (25 productos en 7 categorías)
-- ============================================================
INSERT INTO components (name, category, description, price, stock_quantity) VALUES
-- Procesadores
('Intel Core i9-13900K',          'Procesador',     '24 núcleos (8P+16E), boost 5.8GHz, LGA1700, 125W TDP',          6899.00,  8),
('AMD Ryzen 9 7950X',             'Procesador',     '16 núcleos, boost 5.7GHz, AM5, 170W TDP, sin cooler',            7499.00,  6),
('Intel Core i5-12400F',          'Procesador',     '6 núcleos, boost 4.4GHz, LGA1700, sin gráficos integrados',      2899.00, 20),
('AMD Ryzen 5 5600X',             'Procesador',     '6 núcleos, boost 4.6GHz, AM4, 65W TDP, incluye Wraith Stealth',  2199.00, 18),
-- Tarjetas Gráficas
('NVIDIA GeForce RTX 4090',       'Tarjeta Gráfica','24GB GDDR6X, 16384 CUDA cores, PCIe 4.0 x16, 450W TDP',        24999.00,  4),
('AMD Radeon RX 7900 XTX',        'Tarjeta Gráfica','24GB GDDR6, 6144 Stream Processors, PCIe 4.0 x16',             14999.00,  5),
('NVIDIA GeForce RTX 3060',       'Tarjeta Gráfica','12GB GDDR6, 3584 CUDA cores, PCIe 4.0, 170W TDP',               5499.00, 12),
-- Memoria RAM
('Corsair Vengeance 32GB DDR5',   'Memoria RAM',    'Kit 2x16GB, DDR5-6000, CL36, RGB, XMP 3.0',                     2899.00, 15),
('Kingston Fury Beast 16GB DDR4', 'Memoria RAM',    'Kit 2x8GB, DDR4-3200, CL16, sin RGB, XMP',                       899.00, 30),
('G.Skill Trident Z5 64GB DDR5',  'Memoria RAM',    'Kit 2x32GB, DDR5-6400, CL32, RGB, XMP 3.0',                     5199.00,  7),
-- Almacenamiento
('Samsung 990 Pro 2TB NVMe',      'Almacenamiento', 'PCIe 4.0 x4, 7450/6900 MB/s, forma M.2 2280',                   2299.00, 18),
('WD Black SN850X 1TB',           'Almacenamiento', 'PCIe 4.0 x4, 7300/6600 MB/s, incluye disipador',                1599.00, 22),
('Kingston A2000 500GB NVMe',     'Almacenamiento', 'PCIe 3.0 x4, 2200/2000 MB/s, M.2 2280',                          699.00, 35),
-- Tarjetas Madre
('ASUS ROG Maximus Z790 Hero',    'Tarjeta Madre',  'LGA1700, DDR5, PCIe 5.0, WiFi 6E, ATX, 4x M.2',                9999.00,  3),
('MSI MAG B550 TOMAHAWK',         'Tarjeta Madre',  'AM4, DDR4, PCIe 4.0, ATX, 2x M.2, sin WiFi',                   3299.00, 10),
('Gigabyte B660M DS3H AX',        'Tarjeta Madre',  'LGA1700, DDR4, WiFi 6, Micro-ATX, 2x M.2',                      1899.00, 14),
-- Fuentes de Poder
('Corsair RM1000x 1000W',         'Fuente de Poder','80+ Gold, totalmente modular, 10 años garantía',                 3699.00,  9),
('EVGA SuperNOVA 650 G6 650W',    'Fuente de Poder','80+ Gold, 650W, totalmente modular, 10 años garantía',           1799.00, 16),
('Seasonic Focus GX-850 850W',    'Fuente de Poder','80+ Gold, totalmente modular, Ultra Quiet, 10 años garantía',    2899.00, 11),
-- Enfriamiento
('Noctua NH-D15 Chromax.Black',   'Enfriamiento',   'Disipador doble torre, 2x NF-A15, compatible LGA1700/AM5',       1799.00,  8),
('Corsair iCUE H150i Elite 360mm','Enfriamiento',   'AIO líquida, 3x120mm RGB, compatible LGA1700/AM5',              3499.00,  6),
-- Gabinetes
('NZXT H510 Flow Blanco',         'Gabinete',       'Mid-Tower ATX, frontal mesh, vidrio templado, 2x140mm',          1499.00, 12),
('Fractal Design Meshify C Negro', 'Gabinete',      'Mid-Tower ATX, compacto, alta ventilación, 2x120mm incluidos',   1899.00,  9),
-- Periféricos
('Logitech MX Master 3S',         'Periférico',     'Mouse inalámbrico, 8000 DPI, 7 botones, carga USB-C, Bluetooth', 1299.00, 20),
('Keychron K8 Pro TKL',           'Periférico',     'Teclado mecánico, RGB, Gateron Red, inalámbrico, hot-swap',      1799.00, 15);

-- ============================================================
-- COTIZACIONES
-- 5 FINALIZED  |  3 DRAFT
-- ============================================================
INSERT INTO quotations (customer_name, description, status, created_date) VALUES
('Carlos Mendoza',     'Equipo gaming de entrada',            'FINALIZED', '2025-12-10'),
('Sofía Ramírez',      'PC de trabajo para diseño gráfico',   'FINALIZED', '2026-01-15'),
('Tech Solutions SA',  'Renovación estación de trabajo x3',   'FINALIZED', '2026-02-08'),
('Luis Herrera',       'Upgrade de RAM y almacenamiento',      'FINALIZED', '2026-03-01'),
('Ana García',         'PC workstation para edición de video', 'FINALIZED', '2026-03-28'),
('Roberto Sánchez',    'PC gaming de alto rendimiento',        'DRAFT',     '2026-04-15'),
('Mariana Torres',     'Equipo para oficina en casa',          'DRAFT',     '2026-04-20'),
('DataCenter Norte',   'Servidores y almacenamiento masivo',   'DRAFT',     '2026-04-22');

-- ============================================================
-- ITEMS DE COTIZACIÓN
-- ============================================================

-- Cotización 1: Carlos Mendoza - Gaming entrada (FINALIZED)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(1, 3, 'Intel Core i5-12400F',         1, 2899.00),
(1, 7, 'NVIDIA GeForce RTX 3060',      1, 5499.00),
(1, 9, 'Kingston Fury Beast 16GB DDR4',1,  899.00),
(1,13, 'Kingston A2000 500GB NVMe',    1,  699.00),
(1,22, 'NZXT H510 Flow Blanco',        1, 1499.00);

-- Cotización 2: Sofía Ramírez - Diseño gráfico (FINALIZED)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(2, 1, 'Intel Core i9-13900K',          1, 6899.00),
(2, 6, 'AMD Radeon RX 7900 XTX',        1,14999.00),
(2, 8, 'Corsair Vengeance 32GB DDR5',   2, 2899.00),
(2,11, 'Samsung 990 Pro 2TB NVMe',      2, 2299.00),
(2,14, 'ASUS ROG Maximus Z790 Hero',    1, 9999.00);

-- Cotización 3: Tech Solutions - x3 estaciones (FINALIZED)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(3, 3, 'Intel Core i5-12400F',         3, 2899.00),
(3,16, 'Gigabyte B660M DS3H AX',       3, 1899.00),
(3, 9, 'Kingston Fury Beast 16GB DDR4',6,  899.00),
(3,13, 'Kingston A2000 500GB NVMe',    3,  699.00),
(3,18, 'EVGA SuperNOVA 650 G6 650W',   3, 1799.00);

-- Cotización 4: Luis Herrera - Upgrade RAM+storage (FINALIZED)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(4, 8, 'Corsair Vengeance 32GB DDR5',  1, 2899.00),
(4,11, 'Samsung 990 Pro 2TB NVMe',     1, 2299.00),
(4,12, 'WD Black SN850X 1TB',          1, 1599.00);

-- Cotización 5: Ana García - Workstation video (FINALIZED)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(5, 2, 'AMD Ryzen 9 7950X',             1,  7499.00),
(5,10, 'G.Skill Trident Z5 64GB DDR5',  2,  5199.00),
(5,11, 'Samsung 990 Pro 2TB NVMe',      2,  2299.00),
(5,21, 'Corsair iCUE H150i Elite 360mm',1,  3499.00),
(5,17, 'Corsair RM1000x 1000W',         1,  3699.00);

-- Cotización 6: Roberto Sánchez - Gaming alto rendimiento (DRAFT)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(6, 1, 'Intel Core i9-13900K',          1,  6899.00),
(6, 5, 'NVIDIA GeForce RTX 4090',       1, 24999.00),
(6, 8, 'Corsair Vengeance 32GB DDR5',   1,  2899.00),
(6,11, 'Samsung 990 Pro 2TB NVMe',      1,  2299.00),
(6,17, 'Corsair RM1000x 1000W',         1,  3699.00),
(6,22, 'NZXT H510 Flow Blanco',         1,  1499.00);

-- Cotización 7: Mariana Torres - Oficina en casa (DRAFT)
INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES
(7, 4, 'AMD Ryzen 5 5600X',             1, 2199.00),
(7, 9, 'Kingston Fury Beast 16GB DDR4', 1,  899.00),
(7,13, 'Kingston A2000 500GB NVMe',     1,  699.00),
(7,24, 'Logitech MX Master 3S',         1, 1299.00),
(7,25, 'Keychron K8 Pro TKL',           1, 1799.00);

-- Cotización 8: DataCenter Norte (DRAFT, sin items aún — simula cotización vacía)

-- ============================================================
-- VENTAS (12 ventas en los últimos 5 meses)
-- ============================================================
INSERT INTO sales (customer_name, sale_date, total_amount, notes) VALUES
('Carlos Mendoza',     '2025-12-12', 11495.00, 'Pago en efectivo. Ensamble incluido.'),
('Tienda Online #4521','2026-01-05',  5499.00, 'Envío a domicilio, pago con tarjeta.'),
('Sofía Ramírez',      '2026-01-17', 37095.00, 'Pago en 3 parcialidades. Factura requerida.'),
('Tech Solutions SA',  '2026-02-10', 23988.00, 'Pedido corporativo, transferencia bancaria.'),
('Manuel Castro',      '2026-02-20',  7298.00, 'Pago con tarjeta de débito.'),
('Distribuidora Tech', '2026-03-03',  9999.00, 'Precio mayoreo, factura a nombre de empresa.'),
('Luis Herrera',       '2026-03-05',  6797.00, 'Upgrade completado. Sin garantía de instalación.'),
('Ana García',         '2026-03-30', 27394.00, 'Pedido completo de workstation. Factura solicitada.'),
('Andrés Pérez',       '2026-04-02',  2899.00, 'Venta de mostrador. Pago en efectivo.'),
('Isabella Vega',      '2026-04-10',  8796.00, 'Pago con tarjeta de crédito, sin meses.'),
('GamersHub MX',       '2026-04-15', 15996.00, 'Cliente frecuente, descuento acordado.'),
('Roberto Sánchez',    '2026-04-22',  1299.00, 'Adelanto de cotización. Saldo pendiente.');

-- ============================================================
-- ITEMS DE VENTA
-- ============================================================

-- Venta 1: Carlos Mendoza - 2025-12-12 (PC gaming entrada)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(1, 3, 'Intel Core i5-12400F',         1, 2899.00),
(1, 7, 'NVIDIA GeForce RTX 3060',      1, 5499.00),
(1, 9, 'Kingston Fury Beast 16GB DDR4',1,  899.00),
(1,13, 'Kingston A2000 500GB NVMe',    1,  699.00),
(1,22, 'NZXT H510 Flow Blanco',        1, 1499.00);

-- Venta 2: Tienda Online - 2026-01-05 (RTX 3060 individual)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(2, 7, 'NVIDIA GeForce RTX 3060', 1, 5499.00);

-- Venta 3: Sofía Ramírez - 2026-01-17 (workstation diseño)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(3, 1, 'Intel Core i9-13900K',          1,  6899.00),
(3, 6, 'AMD Radeon RX 7900 XTX',        1, 14999.00),
(3, 8, 'Corsair Vengeance 32GB DDR5',   2,  2899.00),
(3,11, 'Samsung 990 Pro 2TB NVMe',      2,  2299.00),
(3,14, 'ASUS ROG Maximus Z790 Hero',    1,  9999.00);

-- Venta 4: Tech Solutions - 2026-02-10 (3x PC de trabajo, sin GPU)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(4, 3, 'Intel Core i5-12400F',         3, 2899.00),
(4,16, 'Gigabyte B660M DS3H AX',       3, 1899.00),
(4, 9, 'Kingston Fury Beast 16GB DDR4',3,  899.00),
(4,13, 'Kingston A2000 500GB NVMe',    3,  699.00);

-- Venta 5: Manuel Castro - 2026-02-20 (CPU + RAM)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(5, 4, 'AMD Ryzen 5 5600X',             1, 2199.00),
(5, 9, 'Kingston Fury Beast 16GB DDR4', 2,  899.00),
(5,20, 'Noctua NH-D15 Chromax.Black',   1, 1799.00),
(5,18, 'EVGA SuperNOVA 650 G6 650W',    1, 1799.00);

-- Venta 6: Distribuidora Tech - 2026-03-03 (tarjeta madre gama alta)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(6,14, 'ASUS ROG Maximus Z790 Hero', 1, 9999.00);

-- Venta 7: Luis Herrera - 2026-03-05 (upgrade RAM + SSD)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(7, 8, 'Corsair Vengeance 32GB DDR5', 1, 2899.00),
(7,11, 'Samsung 990 Pro 2TB NVMe',    1, 2299.00),
(7,12, 'WD Black SN850X 1TB',         1, 1599.00);

-- Venta 8: Ana García - 2026-03-30 (workstation edición de video)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(8, 2, 'AMD Ryzen 9 7950X',              1,  7499.00),
(8,10, 'G.Skill Trident Z5 64GB DDR5',   2,  5199.00),
(8,11, 'Samsung 990 Pro 2TB NVMe',       2,  2299.00),
(8,21, 'Corsair iCUE H150i Elite 360mm', 1,  3499.00),
(8,17, 'Corsair RM1000x 1000W',          1,  3699.00);

-- Venta 9: Andrés Pérez - 2026-04-02 (solo CPU)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(9, 1, 'Intel Core i9-13900K', 1, 2899.00);

-- Venta 10: Isabella Vega - 2026-04-10 (periféricos + RAM)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(10,24, 'Logitech MX Master 3S',          1, 1299.00),
(10,25, 'Keychron K8 Pro TKL',            1, 1799.00),
(10, 8, 'Corsair Vengeance 32GB DDR5',    2, 2899.00);

-- Venta 11: GamersHub MX - 2026-04-15 (3x RTX 3060 para tienda)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(11, 7, 'NVIDIA GeForce RTX 3060', 3, 5499.00);

-- Venta 12: Roberto Sánchez - 2026-04-22 (adelanto, solo periférico)
INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES
(12,24, 'Logitech MX Master 3S', 1, 1299.00);

-- ============================================================
-- Verificación de totales
-- ============================================================
SELECT 'Componentes:' AS tabla, COUNT(*) AS registros FROM components
UNION ALL
SELECT 'Cotizaciones:', COUNT(*) FROM quotations
UNION ALL
SELECT 'Items cotización:', COUNT(*) FROM quotation_items
UNION ALL
SELECT 'Ventas:', COUNT(*) FROM sales
UNION ALL
SELECT 'Items venta:', COUNT(*) FROM sale_items;
