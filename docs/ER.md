# Diagrama entidad-relación (Mermaid)

```mermaid
erDiagram
    usuarios ||--o{ otp_challenges : "genera"
    usuarios ||--o| control_parental : "tiene"
    usuarios ||--o{ resenas : "escribe"
    peliculas ||--o{ resenas : "recibe"
    usuarios ||--o{ maratones : "crea"
    maratones ||--o{ maraton_items : "contiene"
    peliculas ||--o{ maraton_items : "incluida en"
    usuarios ||--o{ salas : "anfitrion"
    peliculas ||--o{ salas : "se ve en"
    maratones |o--o{ salas : "opcional"
    salas ||--o{ sala_miembros : "tiene"
    usuarios ||--o{ sala_miembros : "participa"
    salas ||--o{ mensajes_sala : "chat"
    usuarios ||--o{ mensajes_sala : "envia"
    peliculas ||--o{ locaciones : "se rodo en"
    locaciones ||--o{ resenas_locacion : "recibe"
    usuarios ||--o{ resenas_locacion : "opina"
    usuarios ||--o{ usuario_insignias : "gana"
    insignias ||--o{ usuario_insignias : "otorgada"
    usuarios ||--o{ historial : "ve"
    peliculas ||--o{ historial : "visto"
    consentimientos_cookies {
        int id PK
        string visitante_id
        bool analiticas
        bool sesion
    }
    usuarios {
        int id PK
        string email UK
        string contrasena "bcrypt"
        string rol
        int nivel
        int xp
    }
    peliculas {
        string id PK
        string titulo
        string genero
        string clasificacion
        decimal rating
    }
```
