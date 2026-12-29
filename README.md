# Task API

A small Java 17 and Spring Boot REST API for creating and managing tasks. It is designed to build and run as a Docker container and exposes Spring Boot health probes for container orchestration.

> Tasks are held in memory. They disappear when the application restarts, and separate ECS tasks do not share task data. Use a shared database before relying on this API for persistent or multi-instance workloads.

## Run locally

You need Java 17+ and Maven 3.9+.

```powershell
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Set `PORT` to change the listening port.

## API

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/tasks` | List tasks |
| `GET` | `/api/tasks/{id}` | Get one task |
| `POST` | `/api/tasks` | Create a task |
| `PATCH` | `/api/tasks/{id}/complete` | Mark a task complete |
| `DELETE` | `/api/tasks/{id}` | Delete a task |
| `GET` | `/actuator/health` | Health check |
| `GET` | `/actuator/health/liveness` | Liveness probe |
| `GET` | `/actuator/health/readiness` | Readiness probe |

Create a task (titles must contain 1–120 non-whitespace characters):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/tasks `
  -ContentType "application/json" -Body '{"title":"Try the container"}'
```

## Build and test

```powershell
mvn test
mvn package
```

## Build and test with Docker

Make sure Docker Desktop is installed and running. From this project folder, build the image:

```powershell
docker build -t task-api:local .
```

Start the container:

```powershell
docker run --rm -d --name task-api -p 8080:8080 task-api:local
```

Wait a few seconds for Spring Boot to start, then check its health and create a task:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/tasks `
  -ContentType "application/json" -Body '{"title":"Test in Docker"}'
Invoke-RestMethod http://localhost:8080/api/tasks
```

Stop the container when you're finished:

```powershell
docker stop task-api
```

If the health check fails, view the container logs with:

```powershell
docker logs task-api
```

The image uses a Java 17 runtime and runs as a non-root user. The application handles termination with graceful shutdown.

## ECS deployment notes

Build and push this image to Amazon ECR, then use it in an ECS task definition. Set the container port to `8080`, configure the load balancer health check path as `/actuator/health/readiness`, and provide sufficient task CPU and memory. For ECS Fargate, the image must be available from ECR in the deployment region. Add a database and externalize configuration/secrets before using this in a persistent or multi-task service.
