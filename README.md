# Proyecto Kafka — Productor y consumidor con Spring Boot

Demostración de mensajería con **Apache Kafka**: un microservicio publica cadenas de texto en un tópico y otro los consume con distintos grupos y particiones. La infraestructura del broker se levanta con Docker Compose; las aplicaciones Spring Boot se ejecutan en la máquina local.

## Tecnologías utilizadas

| Área | Tecnología |
|------|------------|
| Lenguaje y runtime | **Java 25** |
| Framework | **Spring Boot 4.0.5** |
| Mensajería | **Spring Kafka** (`spring-boot-starter-kafka`) |
| API REST | **Spring Web MVC** |
| Utilidades | **Lombok** |
| Build | **Apache Maven** (incluye Maven Wrapper: `mvnw` / `mvnw.cmd`) |
| Contenedores | **Docker** y **Docker Compose** |
| Stack Kafka en Docker | **Confluent Platform 7.5.0** (Zookeeper + Kafka), **Kafdrop** (UI para explorar tópicos) |

---

## Microservicios y finalidad

### `str-producer` (puerto **8000**)

- Expone un endpoint REST **`POST /producer`** que recibe el cuerpo como texto plano (`String`) y lo envía al tópico Kafka **`str-topic`** mediante `KafkaTemplate`.
- Crea el tópico al arrancar (vía `KafkaAdmin`): **`str-topic`** con **2 particiones** y **1 réplica** (adecuado para un broker único en desarrollo).
- Registra en logs partición y offset al confirmar el envío.

### `str-consumer` (puerto **8100**)

- **No** expone lógica de negocio HTTP principal; incluye Web MVC por dependencias del proyecto.
- Se suscribe al tópico **`str-topic`** y demuestra dos enfoques:
  - Un listener con **`group-2`** que consume de **todas las particiones**.
  - Otros listeners en **`group-1`** asignados a **particiones concretas** (`0` y `1`) para ilustrar consumo por partición.
- Los mensajes recibidos se escriben en los logs (`LISTENER 1`, `LISTENER 2`, `LISTENER 3`).

---

## Qué incluye el `docker-compose.yml`

El archivo define una red bridge **`broker-kafka`** y tres servicios (solo infraestructura Kafka; **no** empaqueta los microservicios Java):

| Servicio | Imagen | Descripción breve |
|----------|--------|-------------------|
| **zookeeper** | `confluentinc/cp-zookeeper:7.5.0` | Coordinación para Kafka. Puerto interno **2181**. |
| **kafka** | `confluentinc/cp-kafka:7.5.0` | Broker Kafka. Depende de Zookeeper. **Puerto publicado: 9092** (mapeo `localhost:9092` ↔ broker interno). Variables: `KAFKA_BROKER_ID`, conexión a Zookeeper, listeners `PLAINTEXT` (interno `29092`) y `PLAINTEXT_HOST` (`localhost:9092`), factor de réplica 1 para offsets. |
| **kafdrop** | `obsidiandynamics/kafdrop:latest` | Interfaz web para ver tópicos, particiones y mensajes. **`KAFKA_BROKERCONNECT`** apunta a `kafka:29092` (red Docker). **Puerto en el host: 19000** (contenedor interno 9000). |

Las aplicaciones Spring Boot están configuradas con `bootstrap-servers: localhost:9092`, alineado con el mapeo de puertos del broker.

---

## Requisitos previos en la máquina

Antes de clonar el repositorio y levantar el entorno:

1. **Docker**  
   - Docker Engine y plugin de Compose, o **Docker Desktop** (Windows/macOS), con el daemon en ejecución.

2. **JDK 25**  
   - Los `pom.xml` fijan `java.version` en **25**. Instala un JDK compatible y comprueba con `java -version`.

3. **Maven** (opcional si usas el wrapper)  
   - Para compilar y ejecutar: Maven 3.8+ **o** los scripts `./mvnw` / `mvnw.cmd` incluidos en cada módulo.

4. **Puertos libres**  
   - **9092** (Kafka), **19000** (Kafdrop), **8000** (productor), **8100** (consumidor). Cierra procesos que los ocupen o ajusta configuración si cambias puertos.

---

## Comandos útiles — Docker

Ejecútalo desde la **raíz del repositorio** (donde está `docker-compose.yml`).

### Crear / descargar imágenes y levantar todo

```bash
docker compose pull
docker compose up -d
```

La primera vez, `up` descarga las imágenes si no existen; `pull` actualiza imágenes antes de arrancar.

### Ver estado y logs

```bash
docker compose ps
docker compose logs -f
docker compose logs -f kafka
```

### Detener y eliminar contenedores (mantiene volúmenes si los hubiera)

```bash
docker compose down
```

### Limpieza más agresiva (contenedores, redes; usar con cuidado)

```bash
docker compose down --volumes --remove-orphans
```

### Comprobar que Kafka responde (opcional)

Con el stack arriba, puedes abrir el navegador en **http://localhost:19000** (Kafdrop) y ver el broker y, tras enviar mensajes, el tópico `str-topic`.

---

## Levantar el proyecto completo

1. **Infraestructura Kafka** (en la raíz del proyecto):

   ```bash
   docker compose up -d
   ```

2. **Consumidor** (en una terminal; crea el grupo de consumo y escucha mensajes):

   ```bash
   cd str-consumer
   ./mvnw spring-boot:run
   ```
   En Windows (PowerShell o CMD):
   ```powershell
   cd str-consumer
   .\mvnw.cmd spring-boot:run
   ```

3. **Productor** (en otra terminal):

   ```bash
   cd str-producer
   ./mvnw spring-boot:run
   ```

4. **Probar el envío** (ejemplo con `curl`; el cuerpo es el texto del mensaje):

   ```bash
   curl -X POST http://localhost:8000/producer -H "Content-Type: text/plain" -d "Hola Kafka"
   ```

   Deberías ver trazas en el productor y en el consumidor. En Kafdrop podrás inspeccionar el tópico `str-topic`.

---

## Estructura del repositorio

```
Proyecto-kafka/
├── docker-compose.yml      # Zookeeper, Kafka, Kafdrop
├── str-producer/             # API REST que publica en Kafka
└── str-consumer/             # Listeners que consumen de str-topic
```

---

## Notas

- Este repositorio no incluye **Dockerfile** para los microservicios; el flujo habitual es Compose para Kafka y ejecución local de Spring Boot.
- Asegúrate de que **`docker compose up`** haya terminado correctamente antes de arrancar productor y consumidor, para que `localhost:9092` esté disponible.
