# apireporte

Microservicio principal de la **Plataforma de Prevención de Incendios** — Municipalidad Valle del Sol. Gestiona los reportes de incendios, el sistema "Estoy Bien", y envía alertas automáticas por WhatsApp a los administradores mediante Twilio.

---

## Tecnologías utilizadas

- Java 21
- Spring Boot 3.5
- Spring Data JPA + Hibernate
- PostgreSQL 18
- Maven
- Twilio API (alertas WhatsApp)
- Mapbox Geocoding API (geocodificación inversa)

---

## Requisitos previos

- Java 21 instalado
- PostgreSQL corriendo en puerto 5432
- Base de datos `incendio` creada con usuario `incendio`
- Maven instalado
- apiuser corriendo en puerto 8081
- apihistorico corriendo en puerto 8082
- Cuenta Twilio con sandbox WhatsApp activado

---

## Configuración

Editar `src/main/resources/application.properties`:

```properties
spring.application.name=apireporte
server.port=8083
spring.datasource.url=jdbc:postgresql://localhost:5432/incendio
spring.datasource.username=incendio
spring.datasource.password=123
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
apihistorico.url=http://localhost:8082/apihistorico/guardar
apiuser.url=http://localhost:8081/apiuser
twilio.account.sid=TU_ACCOUNT_SID
twilio.auth.token=TU_AUTH_TOKEN
twilio.whatsapp.from=whatsapp:+14155238886
mapbox.token=TU_MAPBOX_TOKEN
```

---

## Instalación y ejecución

```bash
# Clonar el repositorio
git clone https://github.com/VicenteAndres03/Incendios.git

# Entrar a la carpeta
cd apireporte

# Compilar
mvn clean install

# Ejecutar
mvn spring-boot:run
```

El servicio quedará disponible en `http://localhost:8083`

---

## Endpoints disponibles

### Obtener todos los reportes
```
GET http://localhost:8083/apireporte/reportes
```
Respuesta de ejemplo:
```json
[
  {
    "id": 1,
    "nombre": "Juan Pérez",
    "telefono": "+56912345678",
    "tipoIncendio": "Forestal",
    "descripcion": "Humo visible en el sector",
    "latitud": -33.444,
    "longitud": -70.642,
    "fechaReporte": "2026-06-14T10:00:00",
    "estado": "PENDIENTE",
    "nivelGravedad": "ALTO",
    "correoUsuario": "juan@test.com"
  }
]
```

### Guardar reporte
```
POST http://localhost:8083/apireporte/guardar
```
Body:
```json
{
  "nombre": "Juan Pérez",
  "telefono": "+56912345678",
  "tipoIncendio": "Forestal",
  "descripcion": "Humo visible en el sector",
  "latitud": -33.444,
  "longitud": -70.642,
  "nivelGravedad": "ALTO",
  "correoUsuario": "juan@test.com"
}
```
Respuesta:
```json
"Reporte guardado con id: 1"
```

### Cambiar estado de reporte
```
PUT http://localhost:8083/apireporte/estado/{id}
```
Body:
```json
{
  "estado": "CERRADO"
}
```
Estados disponibles: `PENDIENTE`, `EN_ATENCION`, `CERRADO`

### Obtener reportes por usuario
```
GET http://localhost:8083/apireporte/reportes/usuario/{correo}
```

### Eliminar reporte
```
DELETE http://localhost:8083/apireporte/eliminar/{id}
```

---

## Endpoints Sistema Estoy Bien

### Registrar estado de usuario
```
POST http://localhost:8083/apireporte/estoy-bien/guardar
```
Body:
```json
{
  "nombreUsuario": "Juan Pérez",
  "telefono": "+56912345678",
  "estado": "estoy_bien",
  "mensaje": "Ya evacué hacia el punto de encuentro",
  "latitud": -33.444,
  "longitud": -70.642,
  "correoUsuario": "juan@test.com",
  "idReporte": 1,
  "direccion": "Av. Apoquindo 4501, Las Condes, Santiago"
}
```

### Obtener todos los estados
```
GET http://localhost:8083/apireporte/estoy-bien/todos
```

### Obtener estados por reporte
```
GET http://localhost:8083/apireporte/estoy-bien/reporte/{idReporte}
```

---

## Flujo de alertas WhatsApp

Al registrar un reporte de incendio:
1. Se guarda el reporte en la tabla `reporte`
2. Se obtiene la dirección mediante geocodificación inversa con Mapbox
3. Se consultan los teléfonos de todos los usuarios con rol ADMIN en apiuser
4. Se envía un mensaje WhatsApp a cada admin con los datos del incendio

Para recibir alertas, cada admin debe enviar `join industrial-has` al número `+1 415 523 8886` por WhatsApp.

---

## Ejecución de pruebas

```bash
mvn test
```

---

## Estructura del proyecto

```
apireporte/
├── src/
│   ├── main/
│   │   ├── java/apireporte/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```
