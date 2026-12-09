-- =====================================================================================
-- Datos semilla para la demostración (Apéndice A de la propuesta).
-- Solo se cargan con docker compose (SPRING_FLYWAY_LOCATIONS incluye classpath:db/seed);
-- las pruebas automatizadas trabajan sobre una base limpia.
-- Las fechas se calculan a partir del día en que se levanta el sistema (hora del centro
-- de México), para que la demo siempre muestre servicios actuales.
-- El administrador (admin@ufletsa.com.mx) lo crea la aplicación al arrancar.
-- =====================================================================================

CREATE FUNCTION pg_temp.hoy() RETURNS date LANGUAGE sql AS
    $$ SELECT (CURRENT_TIMESTAMP AT TIME ZONE 'America/Mexico_City')::date $$;

CREATE FUNCTION pg_temp.momento(dias integer, hora time) RETURNS timestamp LANGUAGE sql AS
    $$ SELECT (pg_temp.hoy() + dias) + hora $$;

-- -------------------------------------------------------------------- Clientes (6)
-- 3 agroindustrias de la región, 2 comercios y 1 particular
INSERT INTO clientes (id, razon_social, rfc, contacto, telefono, email, tipo) VALUES
 (1, 'Agrícola Zapotlán S.A. de C.V.',              'AZA040312KJ8',  'Laura Méndez Ochoa',     '3414123456', 'compras@agricolazapotlan.mx',  'EMPRESA'),
 (2, 'Berries del Sur de Jalisco S.P.R. de R.L.',   'BSJ110825QW3',  'Héctor Ramírez Lara',    '3414234567', 'logistica@berriesdelsur.mx',   'EMPRESA'),
 (3, 'Aguacates Selectos de Zapotlán S.A. de C.V.', 'ASZ150210HN5',  'Patricia Gómez Silva',   '3414345678', 'embarques@aguacatesselectos.mx','EMPRESA'),
 (4, 'Materiales El Nevado S.A. de C.V.',           'MEN980617TR2',  'Óscar Villa Prado',      '3414456789', 'ventas@materialeselnevado.mx', 'EMPRESA'),
 (5, 'Abarrotes La Guadalupana S.A. de C.V.',       'AGU070903LM1',  'Gabriela Torres Ruiz',   '3414567890', 'pedidos@laguadalupana.mx',     'EMPRESA'),
 (6, 'María Fernanda Ruiz Contreras',               'RUCM850214AB3', 'María Fernanda Ruiz',    '3411234567', 'mfruiz@correo.mx',             'PARTICULAR');

-- -------------------------------------------------------------------- Unidades (8)
-- 3 tractocamiones, 2 torton, 2 rabón y 1 pick-up
INSERT INTO unidades (id, num_economico, placas, marca, modelo, anio, tipo, capacidad_kg, estatus) VALUES
 (1, 'TC-01', 'JP4521A', 'Kenworth',      'T680',      2022, 'TRACTOCAMION', 30000, 'EN_SERVICIO'),
 (2, 'TC-02', 'JP4522B', 'Freightliner',  'Cascadia',  2021, 'TRACTOCAMION', 30000, 'DISPONIBLE'),
 (3, 'TC-03', 'JP4523C', 'International', 'LT625',     2020, 'TRACTOCAMION', 28000, 'DISPONIBLE'),
 (4, 'TT-01', 'JR7810D', 'International', 'MV607',     2021, 'TORTON',       14000, 'DISPONIBLE'),
 (5, 'TT-02', 'JR7811E', 'Hino',          '500 GH',    2019, 'TORTON',       12000, 'DISPONIBLE'),
 (6, 'RB-01', 'JS3307F', 'Isuzu',         'FVR',       2020, 'RABON',         8000, 'EN_SERVICIO'),
 (7, 'RB-02', 'JS3308G', 'Hino',          '300 XZU',   2022, 'RABON',         7000, 'DISPONIBLE'),
 (8, 'PU-01', 'JT9902H', 'Nissan',        'NP300',     2023, 'PICKUP',        1200, 'DISPONIBLE');

-- -------------------------------------------------------------------- Remolques (4)
INSERT INTO remolques (id, num_economico, placas, tipo, capacidad_kg, estatus, unidad_id) VALUES
 (1, 'RF-01', '58UK3R', 'REFRIGERADA', 28000, 'EN_SERVICIO', 1),
 (2, 'CS-01', '58UK4S', 'CAJA_SECA',   28000, 'DISPONIBLE',  2),
 (3, 'PL-01', '58UK5T', 'PLATAFORMA',  26000, 'DISPONIBLE',  3),
 (4, 'CS-02', '58UK6U', 'CAJA_SECA',   25000, 'DISPONIBLE',  NULL);

-- -------------------------------------------------------------------- Operadores (6)
-- El operador 3 tiene la licencia por vencer para demostrar la alerta (RF-17)
INSERT INTO operadores (id, nombre, licencia_numero, licencia_tipo, licencia_vigencia, telefono) VALUES
 (1, 'Ramón Ortiz Villalobos',    'LFE0012345', 'E', pg_temp.hoy() + 730, '3411001001'),
 (2, 'José Luis Gómez Pérez',     'LFE0023456', 'E', pg_temp.hoy() + 365, '3411001002'),
 (3, 'Juan Carlos Méndez Ruiz',   'LFE0034567', 'E', pg_temp.hoy() + 20,  '3411001003'),
 (4, 'Alfredo Sánchez Torres',    'LFC0045678', 'C', pg_temp.hoy() + 540, '3411001004'),
 (5, 'Miguel Ángel Herrera Díaz', 'LFC0056789', 'C', pg_temp.hoy() + 1095,'3411001005'),
 (6, 'Rosa Elena Vargas Núñez',   'LFB0067890', 'B', pg_temp.hoy() + 700, '3411001006');

-- -------------------------------------------------------------------- Usuarios de demostración
-- Contraseñas (BCrypt): Despacho123!, Contador123!, Cliente123!, Operador123!
INSERT INTO usuarios (id, email, password_hash, rol, cliente_id, operador_id) VALUES
 (1, 'despacho@ufletsa.com.mx',      '$2a$10$pG10tMITUlL6R8TszXwixOCBubZzF4Tn2qeJjFHewgP17RpcdeBKy', 'DISPATCHER', NULL, NULL),
 (2, 'contador@ufletsa.com.mx',      '$2a$10$KXNG4/udX0TsavB96T.oTueKdlD41oG6veMc.6kIRWxVMOgk2TI.6', 'CONTADOR',   NULL, NULL),
 (3, 'compras@agricolazapotlan.mx',  '$2a$10$fkWEcToyWbPatIbmE6Ey0e.sZBlE5kX3q35O/rY3ymFke4m6qqmA2', 'CLIENTE',    1,    NULL),
 (4, 'ramon.ortiz@ufletsa.com.mx',   '$2a$10$YaWHCR4pYuS0dZTPyj0VDOq24w9tfiYTtHGedZGvCNfU2JHkzxcbK', 'OPERADOR',   NULL, 1);

-- -------------------------------------------------------------------- Rutas (6)
INSERT INTO rutas (id, origen, destino, distancia_km, tiempo_estimado_horas) VALUES
 (1, 'Ciudad Guzmán, Jal.', 'Guadalajara, Jal.',      130, 1.75),
 (2, 'Ciudad Guzmán, Jal.', 'Manzanillo, Col.',       200, 2.75),
 (3, 'Ciudad Guzmán, Jal.', 'Zamora, Mich.',          190, 3.00),
 (4, 'Ciudad Guzmán, Jal.', 'Colima, Col.',            95, 1.25),
 (5, 'Ciudad Guzmán, Jal.', 'Ciudad de México, CDMX', 670, 7.50),
 (6, 'Ciudad Guzmán, Jal.', 'Sayula, Jal.',            30, 0.50);

-- -------------------------------------------------------------------- Tarifas (24 + 1 futura)
-- Por ruta y tipo de unidad, vigentes desde el 1 de enero del año en curso
INSERT INTO tarifas (ruta_id, tipo_unidad, precio_por_km, precio_base, vigente_desde)
SELECT r.id, t.tipo, t.por_km, t.base, date_trunc('year', pg_temp.hoy())::date
FROM rutas r
CROSS JOIN (VALUES ('TRACTOCAMION', 32.00, 2500.00),
                   ('TORTON',       20.00, 1450.00),
                   ('RABON',        16.00, 1100.00),
                   ('PICKUP',       10.00,  600.00)) AS t(tipo, por_km, base);

-- Aumento ya registrado para el próximo mes: demuestra la vigencia de tarifas (RF-21)
INSERT INTO tarifas (ruta_id, tipo_unidad, precio_por_km, precio_base, vigente_desde)
VALUES (1, 'TORTON', 21.00, 1500.00, (date_trunc('month', pg_temp.hoy()) + interval '1 month')::date);

-- -------------------------------------------------------------------- Cotizaciones (10)
-- 2 quedan como cotizadas (PENDIENTE); las otras 8 ya se confirmaron como servicio.
-- El monto se calcula con la tarifa vigente: precio base + precio por km × distancia.
INSERT INTO cotizaciones (id, folio, cliente_id, ruta_id, tipo_unidad, tipo_carga, peso_kg, distancia_km,
                          precio_base, precio_por_km, monto, estado, fecha)
SELECT c.id,
       'COT-' || to_char(pg_temp.hoy(), 'YYYY') || '-' || lpad(c.id::text, 3, '0'),
       c.cliente_id, c.ruta_id, c.tipo_unidad, c.tipo_carga, c.peso_kg, r.distancia_km,
       t.precio_base, t.precio_por_km, t.precio_base + t.precio_por_km * r.distancia_km,
       c.estado, pg_temp.momento(c.dias, time '09:00')
FROM (VALUES
        ( 1, 4, 2, 'TORTON',       'MATERIAL_CONSTRUCCION',  9000, 'PENDIENTE',  -1),
        ( 2, 6, 6, 'PICKUP',       'MUDANZA',                 800, 'PENDIENTE',  -1),
        ( 3, 5, 4, 'RABON',        'GENERAL',                5000, 'CONFIRMADA', -2),
        ( 4, 1, 1, 'TORTON',       'AGRICOLA',              11000, 'CONFIRMADA', -3),
        ( 5, 4, 2, 'TRACTOCAMION', 'MATERIAL_CONSTRUCCION', 25000, 'CONFIRMADA', -3),
        ( 6, 2, 5, 'TRACTOCAMION', 'PERECEDERA',            22000, 'CONFIRMADA', -4),
        ( 7, 5, 4, 'RABON',        'GENERAL',                6500, 'CONFIRMADA', -2),
        ( 8, 3, 3, 'TRACTOCAMION', 'AGRICOLA',              20000, 'CONFIRMADA', -6),
        ( 9, 6, 6, 'PICKUP',       'MUDANZA',                 900, 'CONFIRMADA', -5),
        (10, 1, 1, 'TORTON',       'AGRICOLA',              12000, 'CONFIRMADA', -10)
     ) AS c(id, cliente_id, ruta_id, tipo_unidad, tipo_carga, peso_kg, estado, dias)
JOIN rutas r ON r.id = c.ruta_id
JOIN tarifas t ON t.ruta_id = c.ruta_id AND t.tipo_unidad = c.tipo_unidad
              AND t.vigente_desde = date_trunc('year', pg_temp.hoy())::date;

-- -------------------------------------------------------------------- Servicios (8)
-- 1 confirmado, 2 asignados, 2 en tránsito, 2 entregados y 1 facturado.
-- Entrega estimada = carga + tiempo estimado de la ruta.
INSERT INTO servicios (id, folio, cotizacion_id, cliente_id, estado, fecha_carga, fecha_entrega_estimada,
                       costo_total, unidad_id, operador_id, fecha_entrega_real, recibido_por,
                       observaciones_entrega, evidencia_url)
SELECT s.id,
       'FL-' || to_char(pg_temp.hoy(), 'YYYY') || '-' || lpad(s.id::text, 3, '0'),
       s.cotizacion_id, c.cliente_id, s.estado,
       pg_temp.momento(s.dias, s.hora),
       pg_temp.momento(s.dias, s.hora) + interval '1 hour' * r.tiempo_estimado_horas::float8,
       c.monto, s.unidad_id, s.operador_id,
       CASE WHEN s.estado IN ('ENTREGADO', 'FACTURADO')
            THEN pg_temp.momento(s.dias, s.hora) + interval '1 hour' * r.tiempo_estimado_horas::float8 + interval '15 minutes' END,
       s.recibido_por, s.observaciones, s.evidencia
FROM (VALUES
        ( 1,  3, 'CONFIRMADO',  3, time '08:00', NULL::bigint, NULL::bigint, NULL, NULL, NULL),
        ( 2,  4, 'ASIGNADO',    1, time '07:00', 4, 4, NULL, NULL, NULL),
        ( 3,  5, 'ASIGNADO',    2, time '09:00', 3, 2, NULL, NULL, NULL),
        ( 4,  6, 'EN_TRANSITO', 0, time '05:00', 1, 1, NULL, NULL, NULL),
        ( 5,  7, 'EN_TRANSITO', 0, time '06:00', 6, 5, NULL, NULL, NULL),
        ( 6,  8, 'ENTREGADO',  -3, time '06:00', 2, 2, 'Rafael Contreras (almacén)', 'Carga completa, sin daños',
              'https://evidencias.ufletsa.mx/servicios/entrega-006.jpg'),
        ( 7,  9, 'ENTREGADO',  -2, time '10:00', 8, 6, 'María Fernanda Ruiz', 'Mudanza entregada en domicilio',
              'https://evidencias.ufletsa.mx/servicios/entrega-007.jpg'),
        ( 8, 10, 'FACTURADO',  -7, time '08:00', 5, 4, 'Jorge Íñiguez (recepción)', 'Entrega conforme',
              'https://evidencias.ufletsa.mx/servicios/entrega-008.jpg')
     ) AS s(id, cotizacion_id, estado, dias, hora, unidad_id, operador_id, recibido_por, observaciones, evidencia)
JOIN cotizaciones c ON c.id = s.cotizacion_id
JOIN rutas r ON r.id = c.ruta_id;

-- -------------------------------------------------------------------- Seguimiento
INSERT INTO seguimientos (servicio_id, fecha_hora, evento, ubicacion, latitud, longitud, descripcion, registrado_por) VALUES
 -- FL-004: Ciudad de México, en tránsito con una incidencia ya resuelta
 (4, pg_temp.momento(0, time '05:10'), 'SALIDA',      'Ciudad Guzmán, Jal.',                  19.704700, -103.461200, 'Salida con carga refrigerada a 2 °C', 'ramon.ortiz@ufletsa.com.mx'),
 (4, pg_temp.momento(0, time '06:40'), 'EN_RUTA',     'Autopista Guadalajara-Colima, Acatlán', 20.424000, -103.594000, NULL,                                 'ramon.ortiz@ufletsa.com.mx'),
 (4, pg_temp.momento(0, time '07:30'), 'INCIDENCIA',  'Autopista México-Guadalajara km 380',   20.385000, -102.770000, 'Revisión de rutina de la Guardia Nacional', 'ramon.ortiz@ufletsa.com.mx'),
 (4, pg_temp.momento(0, time '08:05'), 'REANUDACION', 'Autopista México-Guadalajara km 380',   20.385000, -102.770000, 'Revisión concluida sin observaciones',  'ramon.ortiz@ufletsa.com.mx'),
 -- FL-005: Colima, en tránsito
 (5, pg_temp.momento(0, time '06:05'), 'SALIDA',      'Ciudad Guzmán, Jal.',                  19.704700, -103.461200, NULL, 'despacho@ufletsa.com.mx'),
 -- FL-006: Zamora, entregado
 (6, pg_temp.momento(-3, time '06:05'), 'SALIDA',     'Ciudad Guzmán, Jal.',                  19.704700, -103.461200, NULL, 'despacho@ufletsa.com.mx'),
 (6, pg_temp.momento(-3, time '07:30'), 'EN_RUTA',    'Jiquilpan, Mich.',                     19.993000, -102.717000, NULL, 'despacho@ufletsa.com.mx'),
 (6, pg_temp.momento(-3, time '09:05'), 'LLEGADA',    'Zamora, Mich.',                        19.985000, -102.284000, 'Arribo al centro de acopio', 'despacho@ufletsa.com.mx'),
 (6, pg_temp.momento(-3, time '09:15'), 'ENTREGA',    'Zamora, Mich.',                        NULL, NULL, 'Entregado a Rafael Contreras (almacén)', 'despacho@ufletsa.com.mx'),
 -- FL-007: Sayula, entregado
 (7, pg_temp.momento(-2, time '10:00'), 'SALIDA',     'Ciudad Guzmán, Jal.',                  19.704700, -103.461200, NULL, 'despacho@ufletsa.com.mx'),
 (7, pg_temp.momento(-2, time '10:35'), 'LLEGADA',    'Sayula, Jal.',                         19.882000, -103.597000, NULL, 'despacho@ufletsa.com.mx'),
 (7, pg_temp.momento(-2, time '10:45'), 'ENTREGA',    'Sayula, Jal.',                         NULL, NULL, 'Entregado a María Fernanda Ruiz', 'despacho@ufletsa.com.mx'),
 -- FL-008: Guadalajara, entregado y facturado
 (8, pg_temp.momento(-7, time '08:00'), 'SALIDA',     'Ciudad Guzmán, Jal.',                  19.704700, -103.461200, NULL, 'despacho@ufletsa.com.mx'),
 (8, pg_temp.momento(-7, time '09:40'), 'LLEGADA',    'Guadalajara, Jal.',                    20.659700, -103.349600, NULL, 'despacho@ufletsa.com.mx'),
 (8, pg_temp.momento(-7, time '10:00'), 'ENTREGA',    'Guadalajara, Jal.',                    NULL, NULL, 'Entregado a Jorge Íñiguez (recepción)', 'despacho@ufletsa.com.mx');

-- -------------------------------------------------------------------- Factura (1, pendiente de pago)
INSERT INTO facturas (folio_fiscal, servicio_id, fecha, subtotal, iva, total, estado)
SELECT upper(gen_random_uuid()::text), s.id, pg_temp.momento(-6, time '12:00'),
       s.costo_total, round(s.costo_total * 0.16, 2), s.costo_total + round(s.costo_total * 0.16, 2), 'PENDIENTE'
FROM servicios s WHERE s.id = 8;

-- -------------------------------------------------------------------- Mantenimientos
INSERT INTO mantenimientos (unidad_id, tipo, descripcion, fecha_programada, kilometraje, costo, estado) VALUES
 (7, 'CORRECTIVO', 'Cambio de clutch',                    pg_temp.hoy() - 25, 98450, 8900.00, 'COMPLETADO'),
 (5, 'PREVENTIVO', 'Servicio de 60,000 km: aceite y filtros', pg_temp.hoy() + 10, NULL, NULL, 'PROGRAMADO'),
 (2, 'PREVENTIVO', 'Revisión de frenos y llantas',        pg_temp.hoy() + 5, NULL, NULL, 'PROGRAMADO');

-- -------------------------------------------------------------------- Secuencias
-- Los siguientes registros creados por la aplicación continúan después de los semilla
SELECT setval(pg_get_serial_sequence('clientes', 'id'),     (SELECT max(id) FROM clientes));
SELECT setval(pg_get_serial_sequence('unidades', 'id'),     (SELECT max(id) FROM unidades));
SELECT setval(pg_get_serial_sequence('remolques', 'id'),    (SELECT max(id) FROM remolques));
SELECT setval(pg_get_serial_sequence('operadores', 'id'),   (SELECT max(id) FROM operadores));
SELECT setval(pg_get_serial_sequence('usuarios', 'id'),     (SELECT max(id) FROM usuarios));
SELECT setval(pg_get_serial_sequence('rutas', 'id'),        (SELECT max(id) FROM rutas));
SELECT setval(pg_get_serial_sequence('cotizaciones', 'id'), (SELECT max(id) FROM cotizaciones));
SELECT setval(pg_get_serial_sequence('servicios', 'id'),    (SELECT max(id) FROM servicios));
SELECT setval('cotizacion_folio_seq', 10);
SELECT setval('servicio_folio_seq', 8);
