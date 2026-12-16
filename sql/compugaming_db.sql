DROP DATABASE IF EXISTS compugaming_db;
CREATE DATABASE compugaming_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE compugaming_db;

CREATE TABLE propietario (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE consola (
    codigo VARCHAR(6) PRIMARY KEY,
    tipo_consola VARCHAR(20) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio_fabricacion INT NOT NULL,
    problema_reportado VARCHAR(250) NOT NULL,
    estado VARCHAR(25) NOT NULL,
    consumo_energetico DOUBLE NULL,
    tipo_almacenamiento VARCHAR(10) NULL,
    voltaje_bateria DOUBLE NULL,
    tamano_pantalla DOUBLE NULL,
    rut_propietario VARCHAR(12) NOT NULL,
    CONSTRAINT fk_consola_propietario FOREIGN KEY (rut_propietario) 
        REFERENCES propietario(rut) 
        ON UPDATE CASCADE 
        ON DELETE RESTRICT
);

INSERT INTO propietario (rut, nombre_completo, telefono) VALUES 
('18.456.789-2', 'Matías Valenzuela Soto', '987654321'),
('19.234.567-K', 'Camila Rojas Muñoz', '912345678');


INSERT INTO consola (codigo, tipo_consola, marca, modelo, anio_fabricacion, problema_reportado, estado, consumo_energetico, tipo_almacenamiento, voltaje_bateria, tamano_pantalla, rut_propietario) VALUES
('482915', 'Sobremesa', 'Sony', 'PlayStation 5', 2021, 'Sobrecalentamiento y ruido excesivo en ventilador', 'EN_DIAGNOSTICO', 220.0, 'SSD', NULL, NULL, '18.456.789-2'),
('739164', 'Portátil', 'Nintendo', 'Nintendo Switch Lite', 2020, 'Drift en joystick izquierdo y pantalla rayada', 'EN_REPARACION', NULL, NULL, 3.8, 5.5, '18.456.789-2'),
('519283', 'Híbrida', 'Nintendo', 'Switch OLED', 2022, 'No carga al conectarla al Dock', 'INGRESADA', 39.0, NULL, 4.3, NULL, '18.456.789-2'),

('846291', 'Sobremesa', 'Microsoft', 'Xbox Series X', 2023, 'Puerto HDMI dañado sin señal de video', 'LISTA_PARA_RETIRO', 315.0, 'SSD', NULL, NULL, '19.234.567-K');
