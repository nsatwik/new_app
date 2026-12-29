# Task API

A small Java 17 and Spring Boot REST API for creating and managing tasks. Maven builds a WAR file for Apache Tomcat 10.1, and the Docker image deploys that WAR to Tomcat.

> Tasks are held in memory. They disappear when the application restarts, and separate ECS tasks do not share task data. Use a shared database before relying on this API for persistent or multi-instance workloads.

## Build the WAR

You need Java 17+ and Maven 3.9+. Run this from the project folder:

```powershell
mvn clean install
```

The deployable WAR is created at `target/task-api.war`.

## Deploy to a local Tomcat

Use Apache Tomcat 10.1 with Java 17. Copy the WAR into Tomcat's `webapps` folder, naming it `ROOT.war` to serve the API from the root URL:

```powershell
Copy-Item .\target\task-api.war C:\path\to\apache-tomcat-10.1\webapps\ROOT.war
```

Replace `C:\path\to\apache-tomcat-10.1` with your Tomcat installation folder, then start Tomcat using its `bin\startup.bat`. The API is available at `http://localhost:8080`.
Open `http://localhost:8080/` for the welcome page, or use the API endpoints below.

## API

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/` | Welcome page |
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

## Run the Tomcat container

After `mvn clean install` creates `target/task-api.war`, make sure Docker Desktop is running and build the image from the project folder:

```powershell
docker build -t task-api:local .
```

The Dockerfile copies the WAR into the Tomcat 10.1 image as `ROOT.war`. Start the container:

```powershell
docker run --rm -d --name task-api -p 8080:8080 task-api:local
```

Wait a few seconds for Tomcat to deploy the WAR, then check its health and create a task:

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

The image runs Tomcat 10.1 on Java 17 as a non-root user. Tomcat listens on port `8080`.

## ECS deployment notes

Build and push this image to Amazon ECR, then use it in an ECS task definition. Set the container port to `8080`, configure the load balancer health check path as `/actuator/health/readiness`, and provide sufficient task CPU and memory. For ECS Fargate, the image must be available from ECR in the deployment region. Add a database and externalize configuration/secrets before using this in a persistent or multi-task service.
