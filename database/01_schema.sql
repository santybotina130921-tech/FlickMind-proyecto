-- FlickMind - esquema de base de datos para MySQL Workbench
-- Ejecutar el script completo en una conexion de MySQL 8 (por ejemplo localhost:3307)

CREATE DATABASE IF NOT EXISTS flickmind
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE flickmind;

CREATE TABLE IF NOT EXISTS usuarios (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombres     VARCHAR(80)  NOT NULL,
    apellidos   VARCHAR(80)  NOT NULL,
    email       VARCHAR(120) NOT NULL,
    contrasena  VARCHAR(60)  NOT NULL COMMENT 'hash bcrypt (60 caracteres)',
    rol         VARCHAR(10)  NOT NULL DEFAULT 'cliente',
    nivel       INT          NOT NULL DEFAULT 1,
    xp          INT          NOT NULL DEFAULT 0,
    activo      TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_usuarios_email (email),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('cliente', 'admin'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS otp_challenges (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    challenge_token  VARCHAR(36) NOT NULL,
    usuario_id       INT         NOT NULL,
    codigo_hash      VARCHAR(60) NOT NULL COMMENT 'hash bcrypt del OTP de 6 digitos',
    expira_en        DATETIME    NOT NULL,
    usado            TINYINT(1)  NOT NULL DEFAULT 0,
    intentos         INT         NOT NULL DEFAULT 0,
    creado_en        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_otp_token (challenge_token),
    CONSTRAINT fk_otp_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS control_parental (
    usuario_id    INT        PRIMARY KEY,
    pin_hash      VARCHAR(60) NULL COMMENT 'hash bcrypt del PIN de 4 digitos',
    permite_pg13  TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_cp_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peliculas (
    id             VARCHAR(36)  PRIMARY KEY,
    titulo         VARCHAR(150) NOT NULL,
    genero         VARCHAR(50)  NOT NULL,
    tipo           VARCHAR(10)  NOT NULL DEFAULT 'PELICULA',
    anio           INT          NOT NULL,
    clasificacion  VARCHAR(10)  NOT NULL,
    rating         DECIMAL(3,1) NOT NULL DEFAULT 0,
    director       VARCHAR(100),
    reparto        VARCHAR(255),
    sinopsis       TEXT,
    poster_url     VARCHAR(255),
    duracion_min   INT,
    video_url      VARCHAR(255),
    imdb_id        VARCHAR(20),
    UNIQUE KEY uk_peliculas_titulo_anio (titulo, anio),
    UNIQUE KEY uk_peliculas_imdb (imdb_id),
    CONSTRAINT ck_peliculas_tipo CHECK (tipo IN ('PELICULA', 'SERIE')),
    CONSTRAINT ck_peliculas_clasif CHECK (clasificacion IN ('G', 'PG', 'PG-13', 'R', 'NC-17', 'TV-MA')),
    CONSTRAINT ck_peliculas_rating CHECK (rating BETWEEN 0 AND 10)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS resenas (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id      INT         NOT NULL,
    pelicula_id     VARCHAR(36) NOT NULL,
    guion           TINYINT     NOT NULL,
    fotografia      TINYINT     NOT NULL,
    banda_sonora    TINYINT     NOT NULL,
    actuacion       TINYINT     NOT NULL,
    comentario      TEXT,
    audio_url       VARCHAR(255),
    audio_segundos  INT,
    transcripcion   TEXT,
    creado_en       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_resena_usuario_pelicula (usuario_id, pelicula_id),
    CONSTRAINT fk_resena_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuarios (id)  ON DELETE CASCADE,
    CONSTRAINT fk_resena_pelicula FOREIGN KEY (pelicula_id) REFERENCES peliculas (id) ON DELETE CASCADE,
    CONSTRAINT ck_resena_guion      CHECK (guion        BETWEEN 1 AND 10),
    CONSTRAINT ck_resena_fotografia CHECK (fotografia   BETWEEN 1 AND 10),
    CONSTRAINT ck_resena_banda      CHECK (banda_sonora BETWEEN 1 AND 10),
    CONSTRAINT ck_resena_actuacion  CHECK (actuacion    BETWEEN 1 AND 10),
    CONSTRAINT ck_resena_audio      CHECK (audio_segundos IS NULL OR audio_segundos BETWEEN 1 AND 60)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS maratones (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id   INT          NOT NULL,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(255),
    publica      TINYINT(1)   NOT NULL DEFAULT 0,
    creado_en    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_maraton_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS maraton_items (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    maraton_id   INT         NOT NULL,
    pelicula_id  VARCHAR(36) NOT NULL,
    orden        INT         NOT NULL DEFAULT 1,
    visto        TINYINT(1)  NOT NULL DEFAULT 0,
    UNIQUE KEY uk_maraton_pelicula (maraton_id, pelicula_id),
    CONSTRAINT fk_item_maraton  FOREIGN KEY (maraton_id)  REFERENCES maratones (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_pelicula FOREIGN KEY (pelicula_id) REFERENCES peliculas (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salas (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(8)   NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    anfitrion_id   INT          NOT NULL,
    pelicula_id    VARCHAR(36)  NOT NULL,
    maraton_id     INT          NULL,
    estado         VARCHAR(10)  NOT NULL DEFAULT 'ABIERTA',
    posicion_seg   INT          NOT NULL DEFAULT 0,
    reproduciendo  TINYINT(1)   NOT NULL DEFAULT 0,
    creado_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_salas_codigo (codigo),
    CONSTRAINT fk_sala_anfitrion FOREIGN KEY (anfitrion_id) REFERENCES usuarios (id)  ON DELETE CASCADE,
    CONSTRAINT fk_sala_pelicula  FOREIGN KEY (pelicula_id)  REFERENCES peliculas (id) ON DELETE CASCADE,
    CONSTRAINT fk_sala_maraton   FOREIGN KEY (maraton_id)   REFERENCES maratones (id) ON DELETE SET NULL,
    CONSTRAINT ck_sala_estado CHECK (estado IN ('ABIERTA', 'CERRADA'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sala_miembros (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    sala_id     INT      NOT NULL,
    usuario_id  INT      NOT NULL,
    unido_en    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sala_miembro (sala_id, usuario_id),
    CONSTRAINT fk_miembro_sala    FOREIGN KEY (sala_id)    REFERENCES salas (id)    ON DELETE CASCADE,
    CONSTRAINT fk_miembro_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mensajes_sala (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    sala_id     INT          NOT NULL,
    usuario_id  INT          NOT NULL,
    contenido   VARCHAR(500) NOT NULL,
    enviado_en  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mensaje_sala    FOREIGN KEY (sala_id)    REFERENCES salas (id)    ON DELETE CASCADE,
    CONSTRAINT fk_mensaje_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS locaciones (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    pelicula_id  VARCHAR(36)  NOT NULL,
    nombre       VARCHAR(120) NOT NULL,
    ciudad       VARCHAR(80),
    pais         VARCHAR(80),
    latitud      DECIMAL(9,6) NOT NULL,
    longitud     DECIMAL(9,6) NOT NULL,
    descripcion  VARCHAR(255),
    CONSTRAINT fk_locacion_pelicula FOREIGN KEY (pelicula_id) REFERENCES peliculas (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS resenas_locacion (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    locacion_id   INT      NOT NULL,
    usuario_id    INT      NOT NULL,
    calificacion  TINYINT  NOT NULL,
    comentario    TEXT,
    foto_url      VARCHAR(255),
    audio_url     VARCHAR(255),
    transcripcion TEXT,
    creado_en     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rl_locacion FOREIGN KEY (locacion_id) REFERENCES locaciones (id) ON DELETE CASCADE,
    CONSTRAINT fk_rl_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuarios (id)   ON DELETE CASCADE,
    CONSTRAINT ck_rl_calificacion CHECK (calificacion BETWEEN 1 AND 5)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS insignias (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    codigo       VARCHAR(30)  NOT NULL,
    nombre       VARCHAR(60)  NOT NULL,
    descripcion  VARCHAR(255),
    icono        VARCHAR(10),
    UNIQUE KEY uk_insignias_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuario_insignias (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id   INT      NOT NULL,
    insignia_id  INT      NOT NULL,
    obtenida_en  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_usuario_insignia (usuario_id, insignia_id),
    CONSTRAINT fk_ui_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuarios (id)  ON DELETE CASCADE,
    CONSTRAINT fk_ui_insignia FOREIGN KEY (insignia_id) REFERENCES insignias (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historial (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id    INT         NOT NULL,
    pelicula_id   VARCHAR(36) NOT NULL,
    progreso_seg  INT         NOT NULL DEFAULT 0,
    visto_en      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_historial_usuario_pelicula (usuario_id, pelicula_id),
    CONSTRAINT fk_hist_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuarios (id)  ON DELETE CASCADE,
    CONSTRAINT fk_hist_pelicula FOREIGN KEY (pelicula_id) REFERENCES peliculas (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS consentimientos_cookies (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    visitante_id  VARCHAR(36) NOT NULL,
    analiticas    TINYINT(1)  NOT NULL DEFAULT 0,
    sesion        TINYINT(1)  NOT NULL DEFAULT 1,
    creado_en     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_cookies_visitante (visitante_id)
) ENGINE=InnoDB;
