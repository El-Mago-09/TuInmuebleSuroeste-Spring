-- ============================================================
-- PROYECTO: TU INMUEBLE SUROESTE
-- Evidencia: GA7-220501096-AA3-EV01
-- Ajustes para la versión con Spring Boot. Ejecutar DESPUÉS de
-- 01_Tu_Inmueble_Suroeste.sql y 02_datos_prueba.sql.
-- ============================================================

USE tu_inmueble_suroeste;

-- 1. Foto principal del inmueble (la usa el catálogo y el detalle).
ALTER TABLE inmuebles
    ADD COLUMN imagen_url VARCHAR(300) NULL AFTER estado;

-- 2. Cuentas de prueba. Las contraseñas se guardan cifradas con BCrypt.
--    Contraseñas en texto plano SOLO para pruebas (ver README):
--      administrador -> Admin2026
--      clientes      -> Cliente2026
UPDATE usuarios
SET nombre = 'Laura', apellido = 'Gómez',
    contrasena = '$2a$10$LPDRyvAiPu4lwCl29/0tqu0kjdsdZr3iCCwXiPvnG.3ZYENmZvN4W'
WHERE id_usuario = 1;

INSERT INTO usuarios (nombre, apellido, correo, telefono, contrasena, rol) VALUES
    ('Admin', 'Suroeste', 'admin@tuinmueble.test', '3001112233',
     '$2a$10$qiQuUERKcn3JJ1Yqu7cyGe98s2QHXl4u7qzQ0zdbmC9uQB/Z.nnW6', 'administrador'),
    ('Carlos', 'Ríos', 'carlos.rios@ejemplo.com', '3104445566',
     '$2a$10$LPDRyvAiPu4lwCl29/0tqu0kjdsdZr3iCCwXiPvnG.3ZYENmZvN4W', 'cliente');

-- 3. Fotos de los inmuebles de 02_datos_prueba.sql
UPDATE inmuebles SET imagen_url = 'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=900&q=70&auto=format&fit=crop'
WHERE id_inmueble = 1;
UPDATE inmuebles SET imagen_url = 'https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=900&q=70&auto=format&fit=crop'
WHERE id_inmueble = 2;

-- 4. Más inmuebles del Suroeste (mismos datos del prototipo front-end)
INSERT INTO inmuebles (id_usuario, titulo, descripcion, tipo, operacion, precio, direccion, municipio, estado, imagen_url) VALUES
    (1, 'Casa moderna con piscina',
     'Casa de dos niveles a 5 minutos del parque principal, con cocina integral abierta, zona BBQ, piscina y vista a las montañas.',
     'casa', 'venta', 480000000.00, 'Vereda La Herrera', 'Jardín', 'disponible',
     'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=900&q=70&auto=format&fit=crop'),
    (1, 'Lote campestre con vista',
     'Lote de 2.500 m² con vista panorámica, acceso vehicular y disponibilidad de servicios públicos.',
     'terreno', 'venta', 320000000.00, 'Vereda Cauca, km 4', 'Jericó', 'disponible',
     'https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=900&q=70&auto=format&fit=crop'),
    (1, 'Casa familiar con jardín',
     'Casa de una planta en barrio residencial, con antejardín, patio interior, cocina integral y garaje cubierto.',
     'casa', 'venta', 390000000.00, 'Barrio El Libertador', 'Ciudad Bolívar', 'disponible',
     'https://images.unsplash.com/photo-1568605114967-8130f3a36994?w=900&q=70&auto=format&fit=crop'),
    (1, 'Apartaestudio amoblado',
     'Apartaestudio amoblado con internet incluido, cerca de la plaza principal.',
     'apartamento', 'arriendo', 1200000.00, 'Carrera 50 # 52-10', 'Fredonia', 'arrendado',
     'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=900&q=70&auto=format&fit=crop'),
    (1, 'Finca cafetera tradicional',
     'Finca de 3 hectáreas con cultivo de café, casa principal tradicional, beneficiadero y casa de mayordomo.',
     'finca', 'venta', 950000000.00, 'Vereda San Antonio', 'Támesis', 'disponible',
     'https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=900&q=70&auto=format&fit=crop'),
    (1, 'Local comercial en el parque',
     'Local de 40 m² sobre el parque principal, con baño y vitrina a la calle.',
     'local', 'arriendo', 2500000.00, 'Calle 30 # 29-15', 'Andes', 'reservado',
     'https://images.unsplash.com/photo-1570129477492-45c003edd2be?w=900&q=70&auto=format&fit=crop');

-- 5. Una solicitud de ejemplo del cliente Carlos (id 3) sobre la casa del río Cauca (id 1)
INSERT INTO solicitudes (id_usuario, id_inmueble, mensaje, estado)
VALUES (3, 1, 'Hola, me interesa la casa. ¿Se puede visitar este sábado en la mañana?', 'pendiente');

SELECT id_usuario, nombre, correo, rol FROM usuarios;
SELECT id_inmueble, titulo, municipio, estado FROM inmuebles;
