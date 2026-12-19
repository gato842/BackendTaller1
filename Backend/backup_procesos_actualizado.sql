
-- Roles
INSERT INTO rol (nombre, estado) VALUES
('ROLE_ADMIN', 1),
('ROLE_USER', 1);


-- Menús
INSERT INTO menu (codm, nombre, estado) VALUES
(1, 'Personal', 1),
(2, 'Administración', 1),
(3, 'Catálogos', 1),
(4, 'Biblioteca', 1),
(5, 'Circulación', 1),
(6, 'Seguridad', 1),
(7, 'Digitales', 1);


INSERT INTO procesos (codp, nombre, enlace, estado) VALUES
(1,  'Personal',              '/personal',            1),
(2,  'Áreas',                 '/areas',               1),
(3,  'Editoriales',           '/editoriales',         1),
(4,  'Tipos',                 '/tipos',               1),
(5,  'Autores',               '/autores',             1),
(6,  'Textos',                '/textos',              1),
(7,  'Ejemplares',            '/ejemplares',          1),
(8,  'Préstamos',             '/prestamos',           1),
(9,  'Devoluciones',          '/devoluciones',        1),
(10, 'Anular devoluciones',   '/anular-devoluciones', 1),
(11, 'Roles',                 '/roles',               1),
(12, 'Menus',                 '/menus',               1),
(13, 'Procesos de menú',      '/procesomenu',         1),
(14, 'Menús por rol',         '/menurol',             1),
(15, 'Roles de usuario',      '/rolusuario',          1),
(16, 'Digitales',             '/digitales',           1);


INSERT INTO menupro (codm, codp) VALUES
-- Personal
(1, 1),
-- Catálogos
(3, 2),
(3, 3),
(3, 4),
(3, 5),
-- Biblioteca
(4, 6),
(4, 7),
-- Circulación
(5, 8),
(5, 9),
(5, 10),
-- Administracion de roles de usuarios
(2, 11),
(2, 15),
-- Seguridad: menus, procesos y asignacion de menus a roles
(6, 12),
(6, 13),
(6, 14),
-- Catalogo digital
(7, 16);


INSERT INTO rolmenu (codm, codr)
SELECT a.codm, r.codr
FROM (VALUES
    (1, 'ROLE_ADMIN'),
    (2, 'ROLE_ADMIN'),
    (3, 'ROLE_ADMIN'),
    (4, 'ROLE_ADMIN'),
    (5, 'ROLE_ADMIN'),
    (6, 'ROLE_ADMIN'),
    (7, 'ROLE_ADMIN'),
    (4, 'ROLE_USER'),
    (5, 'ROLE_USER'),
    (7, 'ROLE_USER')
) AS a(codm, rol_nombre)
JOIN rol r ON r.nombre = a.rol_nombre;


INSERT INTO areas (nombre, estado) VALUES
('Informática', 1),
('Literatura', 1),
('Ciencias Sociales', 1),
('Área inactiva de prueba', 0);


-- Editoriales
INSERT INTO editoriales (nombre, estado) VALUES
('Editorial Andina', 1),
('Editorial Universitaria', 1),
('Ediciones del Valle', 1),
('Editorial inactiva de prueba', 0);


-- Autores
INSERT INTO autores_model (nombre, ap, am, genero, estado) VALUES
('Elena', 'Vargas', 'Rojas', 'F', 1),
('Marco', 'Ríos', 'Paz', 'M', 1),
('Carla', 'Mendoza', 'Flores', 'F', 1),
('Autor', 'Inactivo', 'Prueba', 'M', 0);


-- Tipos
INSERT INTO tipos (nombre, estado, sw) VALUES
('Libro impreso', 1, 0),
('PDF', 1, 1),
('Revista digital', 1, 1),
('Tipo inactivo de prueba', 0, 0);


-- Personas
INSERT INTO persona (nombre, ap, am, genero, estado, tipoper, foto) VALUES
('Lucía', 'Rojas', 'Vargas', 'F', 1, 'P', 'io-images-person-1824147_1920.png'),
('Diego', 'Salinas', 'Mora', 'M', 1, 'P', 'io-images-person-1824147_1920.png'),
('Mario', 'Quiroga', 'Paz', 'M', 1, 'A', 'io-images-person-1824147_1920.png');


-- Datos personales
INSERT INTO datos (ci, codper)
SELECT v.ci, p.codper
FROM (VALUES
    (7010001, 'Lucía', 'Rojas', 'Vargas'),
    (7010002, 'Diego', 'Salinas', 'Mora'),
    (7010003, 'Mario', 'Quiroga', 'Paz')
) AS v(ci, nombre, ap, am)
JOIN persona p
  ON p.nombre = v.nombre
 AND p.ap = v.ap
 AND p.am = v.am;


-- Teléfonos
INSERT INTO telefonos (numero, codper)
SELECT v.numero, p.codper
FROM (VALUES
    (700000001, 'Lucía', 'Rojas', 'Vargas'),
    (700000002, 'Diego', 'Salinas', 'Mora'),
    (700000003, 'Mario', 'Quiroga', 'Paz')
) AS v(numero, nombre, ap, am)
JOIN persona p
  ON p.nombre = v.nombre
 AND p.ap = v.ap
 AND p.am = v.am;


-- Textos
INSERT INTO textos (titulo, resumen, isbn, edicion, fechapub, estado, coda, code)
SELECT v.titulo, v.resumen, v.isbn, v.edicion, v.fechapub,
       1, a.coda, e.code
FROM (VALUES
    ('Guía práctica de programación', 'Texto de prueba para el área de informática.', '9780000000001', 1, DATE '2024-01-15', 'Informática', 'Editorial Andina'),
    ('Introducción a las redes', 'Conceptos básicos de redes y conectividad.', '9780000000002', 1, DATE '2023-06-10', 'Informática', 'Editorial Universitaria'),
    ('Lecturas de literatura', 'Selección de lecturas para pruebas.', '9780000000003', 2, DATE '2022-03-20', 'Literatura', 'Ediciones del Valle'),
    ('Gestión de bibliotecas', 'Material de ejemplo para circulación.', '9780000000004', 1, DATE '2024-05-01', 'Ciencias Sociales', 'Editorial Universitaria'),
    ('Búsqueda y organización de información', 'Texto adicional para probar búsquedas.', '9780000000005', 1, DATE '2021-09-12', 'Ciencias Sociales', 'Editorial Andina')
) AS v(titulo, resumen, isbn, edicion, fechapub, area_nombre, editorial_nombre)
JOIN areas a ON a.nombre = v.area_nombre
JOIN editoriales e ON e.nombre = v.editorial_nombre;


-- Tipos asociados a textos
INSERT INTO tipo_tex (codt, codtipo, docum)
SELECT t.codt, tp.codtipo, NULL
FROM (VALUES
    ('Guía práctica de programación', 'Libro impreso'),
    ('Guía práctica de programación', 'PDF'),
    ('Introducción a las redes', 'Libro impreso'),
    ('Introducción a las redes', 'PDF'),
    ('Lecturas de literatura', 'Libro impreso'),
    ('Gestión de bibliotecas', 'Libro impreso'),
    ('Búsqueda y organización de información', 'Libro impreso'),
    ('Búsqueda y organización de información', 'PDF')
) AS v(titulo, tipo_nombre)
JOIN textos t ON t.titulo = v.titulo
JOIN tipos tp ON tp.nombre = v.tipo_nombre;


-- Relación texto-autor
INSERT INTO texto_autor (codt, coda)
SELECT t.codt, au.coda
FROM (VALUES
    ('Guía práctica de programación', 'Elena', 'Vargas'),
    ('Guía práctica de programación', 'Marco', 'Ríos'),
    ('Introducción a las redes', 'Marco', 'Ríos'),
    ('Lecturas de literatura', 'Elena', 'Vargas'),
    ('Gestión de bibliotecas', 'Carla', 'Mendoza'),
    ('Búsqueda y organización de información', 'Carla', 'Mendoza')
) AS v(titulo, nombre, ap)
JOIN textos t ON t.titulo = v.titulo
JOIN autores_model au
  ON au.nombre = v.nombre
 AND au.ap = v.ap;


-- Ejemplares
INSERT INTO ejemplares (estado, disponible, codt, registra)
SELECT 1, 1, t.codt, 'abc'
FROM textos t
JOIN (VALUES
    ('Guía práctica de programación', 3),
    ('Introducción a las redes', 2),
    ('Lecturas de literatura', 2),
    ('Gestión de bibliotecas', 2),
    ('Búsqueda y organización de información', 2)
) AS v(titulo, copias) ON v.titulo = t.titulo
CROSS JOIN LATERAL generate_series(1, v.copias) AS copia(n);


-- Asignación del usuario administrador
INSERT INTO rolusu (login, codr)
SELECT u.login, r.codr
FROM usuario u
JOIN rol r ON r.nombre = 'ROLE_ADMIN'
WHERE u.login = 'abc';


-- Reinicio de secuencias
SELECT setval(pg_get_serial_sequence('rol', 'codr'), GREATEST(COALESCE(MAX(codr), 1), 1), true) FROM rol;
SELECT setval(pg_get_serial_sequence('menu', 'codm'), GREATEST(COALESCE(MAX(codm), 1), 1), true) FROM menu;
SELECT setval(pg_get_serial_sequence('areas', 'coda'), GREATEST(COALESCE(MAX(coda), 1), 1), true) FROM areas;
SELECT setval(pg_get_serial_sequence('editoriales', 'code'), GREATEST(COALESCE(MAX(code), 1), 1), true) FROM editoriales;
SELECT setval(pg_get_serial_sequence('autores_model', 'coda'), GREATEST(COALESCE(MAX(coda), 1), 1), true) FROM autores_model;
SELECT setval(pg_get_serial_sequence('tipos', 'codtipo'), GREATEST(COALESCE(MAX(codtipo), 1), 1), true) FROM tipos;
SELECT setval(pg_get_serial_sequence('persona', 'codper'), GREATEST(COALESCE(MAX(codper), 1), 1), true) FROM persona;
SELECT setval(pg_get_serial_sequence('textos', 'codt'), GREATEST(COALESCE(MAX(codt), 1), 1), true) FROM textos;
SELECT setval(pg_get_serial_sequence('tipo_tex', 'codtx'), GREATEST(COALESCE(MAX(codtx), 1), 1), true) FROM tipo_tex;
SELECT setval(pg_get_serial_sequence('ejemplares', 'codinv'), GREATEST(COALESCE(MAX(codinv), 1), 1), true) FROM ejemplares;