-- FlickMind - datos de ejemplo (ejecutar despues de 01_schema.sql)
USE flickmind;

INSERT IGNORE INTO peliculas (id, titulo, genero, tipo, anio, clasificacion, rating, director, reparto, sinopsis, duracion_min, video_url) VALUES
('p1',  'Neon Horizon',      'Sci-Fi',    'PELICULA', 2025, 'PG-13', 8.4, 'Elena Varga',  'M. Ríos, T. Okafor, J. Lin',  'Una cartógrafa descubre que el horizonte guarda un mensaje del futuro.', 134, 'https://cdn.flickmind.example/video/p1_{calidad}.mp4'),
('p2',  'El Último Reel',    'Drama',     'PELICULA', 2024, 'R',     7.9, 'Marco Silva',  'A. Duarte, P. Ruiz',          'Un proyeccionista afronta el cierre del último cine de su ciudad.', 118, 'https://cdn.flickmind.example/video/p2_{calidad}.mp4'),
('p3',  'Mar de Cobalto',    'Aventura',  'PELICULA', 2023, 'PG',    8.0, 'Inés Duarte',  'L. Mora, S. Kim',             'Una familia cruza el océano en un velero heredado.', 112, 'https://cdn.flickmind.example/video/p3_{calidad}.mp4'),
('p4',  'Código Aurora',     'Thriller',  'PELICULA', 2025, 'PG-13', 7.6, 'Tomás Okafor', 'N. Vega, R. Ortiz',           'Una analista descubre un mensaje oculto en el cielo boreal.', 109, 'https://cdn.flickmind.example/video/p4_{calidad}.mp4'),
('p5',  'Nocturno 7',        'Terror',    'PELICULA', 2022, 'NC-17', 7.1, 'Darío Peña',   'C. Rey, B. Salas',            'Siete vecinos quedan atrapados en un edificio sin luz.', 101, 'https://cdn.flickmind.example/video/p5_{calidad}.mp4'),
('p6',  'Casa de Papel Sol', 'Comedia',   'PELICULA', 2024, 'PG',    7.8, 'Lucía Fernández', 'G. Pardo, E. Lara',        'Tres hermanos heredan una papelería y un misterio.', 96, 'https://cdn.flickmind.example/video/p6_{calidad}.mp4'),
('p7',  'Ecos de Plata',     'Misterio',  'PELICULA', 2023, 'PG-13', 8.2, 'Hugo Ramos',   'V. Castro, D. Nieto',         'Un detective escucha voces en una radio abandonada.', 121, 'https://cdn.flickmind.example/video/p7_{calidad}.mp4'),
('p8',  'Ruta 66 Norte',     'Road movie','PELICULA', 2021, 'PG-13', 7.4, 'Sam Whitaker', 'J. Cole, M. Ortega',         'Dos desconocidos comparten un auto y una promesa.', 105, 'https://cdn.flickmind.example/video/p8_{calidad}.mp4'),
('p9',  'Piel de Neón',      'Drama',     'PELICULA', 2025, 'R',     8.3, 'Camila Ortiz', 'S. Rey, F. Luna',             'Una artista de la noche busca su propia voz.', 126, 'https://cdn.flickmind.example/video/p9_{calidad}.mp4'),
('p10', 'Luna Bit',          'Animación', 'PELICULA', 2024, 'G',     8.5, 'Julia Lin',    'Voces: A. Paz, K. Soto',      'Un robot pequeño aprende a soñar en una ciudad de colores.', 92, 'https://cdn.flickmind.example/video/p10_{calidad}.mp4'),
('p11', 'Tormenta Fría',     'Acción',    'SERIE',    2023, 'TV-MA', 7.2, 'Ivo Marchetti','R. Blanco, T. Aranda',        'Un equipo de rescate enfrenta una tormenta sin precedentes.', 50, 'https://cdn.flickmind.example/video/p11_{calidad}.mp4'),
('p12', 'Sombra Roja',       'Noir',      'PELICULA', 2022, 'R',     7.7, 'Greta Haas',   'L. Ibarra, O. Pinto',         'Una periodista sigue la pista de un fantasma en la ciudad.', 114, 'https://cdn.flickmind.example/video/p12_{calidad}.mp4');

INSERT IGNORE INTO locaciones (id, pelicula_id, nombre, ciudad, pais, latitud, longitud, descripcion) VALUES
(1, 'p1', 'Puente de Cristal',   'Lisboa',   'Portugal', 38.713900, -9.139400,  'Escena final de Neon Horizon'),
(2, 'p1', 'Mirador del Faro',    'Oporto',   'Portugal', 41.150000, -8.670000,  'Escena de la cartógrafa'),
(3, 'p3', 'Bahía de Cobalto',    'Cartagena','Colombia', 10.391000, -75.479400, 'Llegada del velero'),
(4, 'p7', 'Estación Abandonada', 'Salento',  'Colombia', 4.637200,  -75.571100, 'La radio abandonada'),
(5, 'p8', 'Ruta del Desierto',   'Tatacoa',  'Colombia', 3.230000,  -75.170000, 'Tramo inicial del viaje');

INSERT IGNORE INTO insignias (id, codigo, nombre, descripcion, icono) VALUES
(1, 'MARATONISTA',      'Maratonista',      'Ve 10 títulos',                         '🏃'),
(2, 'MENTE_CINEFILA',   'Mente Cinéfila',   'Publica 5 reseñas técnicas',            '🧠'),
(3, 'OJO_FOTOGRAFO',    'Ojo de Fotógrafo', 'Da 9 o más en fotografía 3 veces',      '📷'),
(4, 'VIAJERO_SETS',     'Viajero de Sets',  'Reseña una locación de rodaje',         '📍'),
(5, 'VOZ_PUBLICO',      'Voz del Público',  'Publica una audio-reseña',              '🎙'),
(6, 'ANFITRION_VIP',    'Anfitrión VIP',    'Crea 3 salas de Watch Party',           '👑');
