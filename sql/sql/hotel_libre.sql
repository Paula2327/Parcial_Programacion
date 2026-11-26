CREATE DATABASE IF NOT EXISTS hotel_libre;
USE hotel_libre;

DROP TABLE IF EXISTS reservas;
DROP TABLE IF EXISTS habitaciones;

CREATE TABLE habitaciones (
    numero VARCHAR(3) PRIMARY KEY,
    piso INT NOT NULL,
    capacidad INT NOT NULL,
    tipo VARCHAR(15) NOT NULL
);

CREATE TABLE reservas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_habitacion VARCHAR(3) NOT NULL,
    huesped VARCHAR(120) NOT NULL,
    fecha_entrada DATE NOT NULL,
    fecha_salida DATE NOT NULL,
    num_personas INT NOT NULL,
    desayuno BOOLEAN NOT NULL DEFAULT FALSE,
    parqueadero BOOLEAN NOT NULL DEFAULT FALSE,
    salida_tardia BOOLEAN NOT NULL DEFAULT FALSE,
    consumo_minibar DOUBLE NOT NULL DEFAULT 0.0,
    CONSTRAINT fk_reserva_habitacion
        FOREIGN KEY (numero_habitacion) REFERENCES habitaciones(numero)
);

-- Habitaciones iniciales de ejemplo (primer dígito coincide con el piso)
INSERT INTO habitaciones (numero, piso, capacidad, tipo) VALUES
('101', 1, 1, 'SENCILLA'),
('102', 1, 3, 'DOBLE'),
('201', 2, 1, 'SENCILLA'),
('202', 2, 3, 'DOBLE'),
('301', 3, 4, 'SUITE');