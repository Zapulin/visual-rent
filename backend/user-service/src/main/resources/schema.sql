-- Afegeixo la nova columna role
ALTER TABLE "user"
ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'USER';

-- Dades inicials amb la columna role actualitzada
INSERT INTO "user" (full_Name, email, password, phone_number, role)
VALUES 
('Juan Palomo', 'juanpa@gmail.com', '12345', 654233521, 'USER'),
('Juana Paloma', 'juanpa@uoc.edu', '12345', 654233521, 'ADMIN'),
('Francisco Pérez', 'fperez@gmail.com', 'blabla', 612446666, 'USER'),
('José Manuel García', 'jmgarcia@terra.es', 'manue', 608721126, 'USER'),
('Carles Vidal', 'vidal_c@gmail.com', 'admin', 654233521, 'USER'),
('Nil Carbonell', 'neil@gmail.com', 'root', 654233521, 'USER');
