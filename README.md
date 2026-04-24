# Smart Campus Sensor & Room Management API

A JAX-RS RESTful web service for managing campus rooms and IoT sensors as part of the "Smart Campus" initiative. Built with Jersey 2.39.1 on Java 11, packaged as a WAR and deployed to Apache Tomcat.

---

## Table of Contents

- [API Design Overview](#api-design-overview)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Build & Run Instructions](#build--run-instructions)
- [API Endpoints Reference](#api-endpoints-reference)
- [Sample curl Commands](#sample-curl-commands)
- [Error Handling](#error-handling)
- [Conceptual Report (Question Answers)](#conceptual-report-question-answers)

---

## API Design Overview

The API follows REST architectural principles and is versioned under `/api/v1`. It manages three core resources:

| Resource | Path | Description |
|---|---|---|
| Discovery | `GET /api/v1/discovery` | API metadata and navigation links |
| Rooms | `/api/v1/rooms` | Campus room lifecycle management |
| Sensors | `/api/v1/sensors` | IoT sensor registration and monitoring |
| Sensor Readings | `/api/v1/sensors/{id}/readings` | Historical measurement log per sensor |

**Key design decisions:**

- **In-memory storage** via a thread-safe singleton `DataStore` using `ConcurrentHashMap`.
- **Resource nesting** — sensor readings are exposed as a sub-resource of sensors via the Sub-Resource Locator pattern.
- **Business rule enforcement** — a room cannot be deleted while it holds sensors; a sensor in `MAINTENANCE` status rejects new readings.
- **Structured error responses** — all exceptions are mapped to clean JSON bodies. No raw stack traces are ever exposed.
- **Hypermedia hints** — creation responses include a `link` field pointing to the newly created resource.

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 11 |
| JAX-RS Implementation | Jersey 2.39.1 |
| JSON Serialisation | Jackson 2.15.2 |
| Build Tool | Maven 3.x |
| Servlet Container | Apache Tomcat 9.x (WAR deployment) |
| Data Store | `ConcurrentHashMap` / `ArrayList` (in-memory) |

> **Note:** No database is used. All data is held in memory and will reset on server restart.

---

## Project Structure

```
SmartCampusAPI/
├── pom.xml
└── src/main/java/com/smartcampus/
    ├── application/
    │   ├── SmartCampusApp.java        # @ApplicationPath("/api/v1") entry point
    │   ├── DataStore.java             # Singleton in-memory store
    │   └── ResponseHelper.java        # Utility for building JSON maps
    ├── model/
    │   ├── Room.java
    │   ├── Sensor.java
    │   └── SensorReading.java
    ├── resource/
    │   ├── DiscoveryResource.java     # GET /api/v1/discovery
    │   ├── RoomResource.java          # /api/v1/rooms
    │   ├── SensorResource.java        # /api/v1/sensors
    │   └── SensorReadingResource.java # /api/v1/sensors/{id}/readings (sub-resource)
    ├── exception/
    │   ├── RoomNotEmptyException.java
    │   ├── LinkedResourceNotFoundException.java
    │   └── SensorUnavailableException.java
    └── mapper/
        ├── RoomNotEmptyExceptionMapper.java          # → 409 Conflict
        ├── LinkedResourceNotFoundExceptionMapper.java # → 422 Unprocessable Entity
        ├── SensorUnavailableExceptionMapper.java      # → 403 Forbidden
        └── GlobalExceptionMapper.java                 # → 500 Internal Server Error
```

---

## Build & Run Instructions

### Prerequisites

- Java 11 or higher (`java -version`)
- Maven 3.6+ (`mvn -version`)
- Apache Tomcat 9.x ([Download](https://tomcat.apache.org/download-90.cgi))

### Step 1 — Clone the repository

```bash
git clone https://github.com/<your-username>/SmartCampusAPI.git
cd SmartCampusAPI
```

### Step 2 — Build the WAR file

```bash
mvn clean package
```

The compiled artifact will be at `target/SmartCampusAPI.war`.

### Step 3 — Deploy to Tomcat

Copy the WAR into Tomcat's `webapps` directory:

```bash
cp target/SmartCampusAPI.war /path/to/tomcat/webapps/
```

### Step 4 — Start Tomcat

```bash
/path/to/tomcat/bin/startup.sh      # Linux/macOS
/path/to/tomcat/bin/startup.bat     # Windows
```

Tomcat will auto-deploy the WAR. The API is ready at:

```
http://localhost:8080/SmartCampusAPI/api/v1
```

### Step 5 — Verify deployment

```bash
curl http://localhost:8080/SmartCampusAPI/api/v1/discovery
```

You should receive a JSON object with API metadata and resource links.

---

## API Endpoints Reference

### Discovery

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/v1/discovery` | API metadata and navigation links | 200 |

### Rooms — `/api/v1/rooms`

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/v1/rooms` | List all rooms | 200 |
| POST | `/api/v1/rooms` | Create a new room | 201 |
| GET | `/api/v1/rooms/{roomId}` | Get room by ID | 200 |
| DELETE | `/api/v1/rooms/{roomId}` | Delete a room (fails if sensors are assigned) | 200 |

### Sensors — `/api/v1/sensors`

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/v1/sensors` | List all sensors (optional `?type=` filter) | 200 |
| POST | `/api/v1/sensors` | Register a new sensor | 201 |
| GET | `/api/v1/sensors/{sensorId}` | Get sensor by ID | 200 |
| DELETE | `/api/v1/sensors/{sensorId}` | Delete a sensor | 200 |

### Sensor Readings — `/api/v1/sensors/{sensorId}/readings`

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/v1/sensors/{sensorId}/readings` | Get all readings for a sensor | 200 |
| POST | `/api/v1/sensors/{sensorId}/readings` | Record a new reading (updates sensor's `currentValue`) | 201 |

---

## Sample curl Commands

> Base URL: `http://localhost:8080/SmartCampusAPI`

### 1. Discover the API

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/discovery \
  -H "Accept: application/json"
```

### 2. Create a Room

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 50
  }'
```

### 3. Register a Sensor in that Room

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "CO2-001",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 0.0,
    "roomId": "LIB-301"
  }'
```

### 4. Post a Sensor Reading

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 412.5
  }'
```

### 5. Filter Sensors by Type

```bash
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=CO2" \
  -H "Accept: application/json"
```

### 6. Retrieve All Readings for a Sensor

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/sensors/CO2-001/readings \
  -H "Accept: application/json"
```

### 7. Attempt to Delete a Room with Active Sensors (409 error)

```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301 \
  -H "Accept: application/json"
```

### 8. Register a Sensor with a Non-Existent Room (422 error)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-999",
    "type": "Temperature",
    "roomId": "GHOST-ROOM"
  }'
```

---

## Error Handling

All exceptions are caught and mapped to structured JSON responses. No Java stack trace is ever returned to the client.

| Exception | HTTP Status | Scenario |
|---|---|---|
| `RoomNotEmptyException` | 409 Conflict | Deleting a room that still has sensors assigned |
| `LinkedResourceNotFoundException` | 422 Unprocessable Entity | Creating a sensor with a non-existent `roomId` |
| `SensorUnavailableException` | 403 Forbidden | Posting a reading to a sensor in `MAINTENANCE` status |
| Any other `Throwable` | 500 Internal Server Error | Unexpected runtime errors (global safety net) |

**Example error response body:**

```json
{
  "error": "Room 'LIB-301' cannot be deleted because it still has 1 sensor(s) assigned: [CO2-001]",
  "status": 409
}
```

---

## Conceptual Report (Question Answers)

### Part 1 – Setup

**Q: What is default JAX-RS resource lifecycle and how does it affect shared data?**

By default, JAX-RS creates a new instance of each resource class for every incoming HTTP request (per-request lifecycle). This means fields on the resource class are not shared between requests. In this project, mutable state is intentionally kept out of resource classes; instead, all data lives in DataStore, which is a ConcurrentHashMap-backed singleton. This approach prevents race conditions because ConcurrentHashMap allows safe concurrent reads and writes without external synchronisation. If mutable instance variables were used directly on a per-request resource class, there would be no sharing; but if a singleton resource (@Singleton) were used, unsynchronised field access across concurrent requests would risk data corruption and lost updates.

**Q: Why is HATEOAS important in REST APIs?**

HATEOAS refers to incorporating navigational links in API responses so that the client can learn which actions are possible next without resorting to out-of-band documentation. For instance, when the creation of a room succeeds, an API will include the link field in the response, which points to `/api/v1/rooms/{id}`, this tells the client which endpoint to use to fetch or otherwise work with the newly created resource. The following advantages accrue to the client programmer through the implementation of HATEOAS.

---

### Part 2 — Room Management

**Q: Should a list endpoint return only IDs or full objects?**

Returning only IDs in a list response minimises payload size and server processing, which matters when there are thousands of rooms. However, clients then need to make a separate GET request per ID to retrieve usable data, multiplying network round trips (the N+1 problem). Returning full room objects delivers all data in one call, reducing latency for clients that need details, but increases payload size and serialisation cost. The optimal strategy depends on use case — a dashboard listing room names needs full objects, while an internal reference-check only needs IDs. This API returns full objects for simplicity and usability.

**Q: Is DELETE idempotent in this implementation?**

According to the HTTP specification, it is noted that the DELETE method is idempotent. This means that sending identical DELETE requests should yield identical state for the server. The first DELETE request sent to delete a room returns a 200 OK response and deletes that room from the server. If another DELETE request is sent to attempt to delete the same room, a 404 Not Found response would be returned, since the room no longer exists. The response codes for both requests are different, but the server interacts with the client in the same manner after both requests have been sent, thus satisfying the semantic definition of both requests as being idempotent.

---

### Part 3 — Sensor Filtering

**Q: What happens if a client sends the wrong Content-Type to a `@Consumes(APPLICATION_JSON)` endpoint?**

The endpoint will only accept requests from clients using the `application/json` header via the `@Consumes(MediaType.APPLICATION_JSON)` annotation to specify the content type of the incoming request. If the client sends the request as either `text/plain` or `application/xml`, then the JAX-RS implementation (Jersey) will not be able to find any matching resource method and will automatically respond to that client with a 415 Unsupported Media Type (HTTP) error prior to executing any resource method. This will protect the application against processing any invalid input and will serve as a way to reject invalid input before invoking your business logic.

**Q: Why use `?type=CO2` instead of `/sensors/type/CO2`?**

Using `@QueryParam` (e.g., `GET /sensors?type=CO2`) is preferred for filtering because query parameters are semantically optional — they narrow or sort an existing collection without changing the identity of the resource being addressed. The base resource `/sensors` remains a stable, cacheable URL. Embedding the filter in the path (e.g., `/sensors/type/CO2`) implies a distinct resource hierarchy, which is misleading — `CO2` is a filter criterion, not a sub-resource. Query parameters also compose naturally (e.g., `?type=CO2&status=ACTIVE`), while path segments for filtering quickly become unwieldy and non-standard.

---

### Part 4 — Sub-Resources

**Q: What are the benefits of the Sub-Resource Locator pattern?**

The Sub-Resource Locator pattern lets a root resource method return an object (not a Response) that JAX-RS hands control to for further path processing. In this project, `SensorResource.getReadingsResource()` is annotated with only `@Path("/{sensorId}/readings")` (no HTTP method annotation) and returns a `SensorReadingResource` instance. JAX-RS then dispatches GET and POST on that sub-path to the returned object. This keeps `SensorResource` focused on sensor CRUD and moves reading logic into `SensorReadingResource`, improving separation of concerns. In large APIs with many nested resources, this avoids a single monolithic controller class with hundreds of methods, making the code more maintainable, testable, and easier to navigate.

---

### Part 5 — Error Handling

**Q: Why use 422 instead of 404 when a roomId in the request body doesn't exist?**

When the client POST's an invalid roomId to `/sensors`, this is a logical issue. The ability to POST to `/api/v1/sensors` is provided, and the payload was syntactically valid; however the logic failed, therefore the 404 Not Found response code is in error. The room object referenced by this POST does not exist. A 422 Unprocessable Entity response code will let the client developers know that the server received and parsed the request but could not process it due to a logical validation error; therefore, they can fix their payload rather than going back and verifying they have called the proper endpoint.

**Q: Why is exposing a Java stack trace a security risk?**

There are multiple security risks from the API consumer's perspective when raw Java stack traces are returned from an API. Stack traces provide the attacker with everything they need to know about internal class names, package structures and library versions, allowing the attacker to identify the associated known vulnerabilities with each version of the class or library. They expose file path names, revealing server directory structure, allowing for directory traversal attacks. They disclose the technology stack being used (e.g. Jersey, Tomcat, Java 11), narrowing the attack surface for targeted method exploits. They may expose parts of the business logic and/or data model by including entity names, IDs or similar SQL expressions in the exception message. This project uses the global ExceptionMapper to capture all unhandled exceptions and provide the consumer with a generic 500 response, preventing internal details from reaching the end user.
