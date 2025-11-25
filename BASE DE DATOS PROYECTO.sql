USE biblioteca;

CREATE TABLE rol_usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE permisos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE rol_permisos (
    rol_id BIGINT NOT NULL,
    permiso_id BIGINT NOT NULL,
    PRIMARY KEY (rol_id, permiso_id),
    FOREIGN KEY (rol_id) REFERENCES rol_usuarios(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (permiso_id) REFERENCES permisos(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    correo VARCHAR(200) UNIQUE,
    password VARCHAR(255),
    rol_id BIGINT NOT NULL,
    FOREIGN KEY (rol_id) REFERENCES rol_usuarios(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE precio_multas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    valor_por_dia DOUBLE NOT NULL,
    vigente_desde DATE NOT NULL
);

CREATE TABLE autores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL
);

CREATE TABLE generos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL
);

CREATE TABLE editoriales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL
);

CREATE TABLE libros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    genero_id BIGINT NOT NULL,
    editorial_id BIGINT NOT NULL,
    isbn VARCHAR(100),
    publicacion VARCHAR(100),
    FOREIGN KEY (genero_id) REFERENCES generos(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (editorial_id) REFERENCES editoriales(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE libro_autores (
    libro_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    PRIMARY KEY (libro_id, autor_id),
    FOREIGN KEY (libro_id) REFERENCES libros(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (autor_id) REFERENCES autores(id)
        ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE ejemplares (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(100) NOT NULL UNIQUE,
    libro_id BIGINT NOT NULL,
    disponible BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (libro_id) REFERENCES libros(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE prestamos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    ejemplar_id BIGINT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion DATE NOT NULL,
    devuelto BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (ejemplar_id) REFERENCES ejemplares(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE multas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prestamo_id BIGINT NOT NULL UNIQUE,
    precio_multa_id BIGINT NOT NULL,
    dias_atraso INT NOT NULL,
    total DOUBLE NOT NULL,
    FOREIGN KEY (prestamo_id) REFERENCES prestamos(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (precio_multa_id) REFERENCES precio_multas(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT INTO rol_usuarios (nombre) VALUES 
('ADMIN'),
('CLIENTE'),
('BIBLIOTECARIO');

INSERT INTO permisos (nombre) VALUES 
('GESTIONAR_LIBROS'),
('GESTIONAR_USUARIOS'),
('REALIZAR_PRESTAMOS');

INSERT INTO rol_permisos VALUES 
(1, 1),
(1, 2),
(2, 3);

INSERT INTO usuarios (nombre, correo, password, rol_id) VALUES
('Administrador', 'admin@bib.com', '1234', 1),
('Angel Hernandez', 'angel@bib.com', '1234', 2),
('Juan Ochoa', 'juan@bib.com', '1234', 2),
('Luis Taborda', 'luis@bib.com', '1234', 2);

INSERT INTO precio_multas (valor_por_dia, vigente_desde) VALUES
(2000, '2024-01-01'),
(2500, '2024-06-01'),
(3000, '2025-01-01');

INSERT INTO autores (nombre) VALUES
('Gabriel García Márquez'),
('J. K. Rowling'),
('Stephen King');

INSERT INTO generos (nombre) VALUES
('Novela'),
('Fantasía'),
('Terror');

INSERT INTO editoriales (nombre) VALUES
('Norma'),
('Watppad'),
('Shonen');

INSERT INTO libros (titulo, genero_id, editorial_id, isbn, publicacion) VALUES
('Cien Años de Soledad', 1, 3, '978958888', '1967'),
('Harry Potter y la Piedra Filosofal', 2, 2, '978847888', '1997'),
('El Resplandor', 3, 1, '978030774', '1977');

INSERT INTO libro_autores VALUES
(1, 1),
(2, 2),
(3, 3);

INSERT INTO ejemplares (codigo, libro_id, disponible) VALUES
('LIB001-001', 1, TRUE),
('LIB001-002', 1, TRUE),
('LIB002-001', 2, TRUE);

INSERT INTO prestamos (usuario_id, ejemplar_id, fecha_prestamo, fecha_devolucion, devuelto) VALUES
(2, 1, '2025-01-10', '2025-01-25', FALSE),
(3, 2, '2025-01-05', '2025-01-20', TRUE),
(2, 3, '2025-01-12', '2025-01-27', FALSE);

INSERT INTO multas (prestamo_id, precio_multa_id, dias_atraso, total) VALUES
(1, 3, 5, 7500),
(2, 2, 2, 2400),
(3, 1, 1, 1000);
select* FROM multas;