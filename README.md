# Jenkins CI/CD Pipeline with Docker, SonarQube, Trivy and Kubernetes

An end-to-end CI/CD project that automates building, testing, code quality analysis, containerization, vulnerability scanning, Docker Hub publishing, and Kubernetes deployment of a Java Spring Boot REST API.

## Project Overview

This project demonstrates an automated DevOps workflow using Jenkins, Docker, SonarQube, Trivy, Docker Hub, and Kubernetes (Minikube).

A GitHub change triggers Jenkins, which builds and tests the application, analyzes code quality, scans the Docker image, publishes a versioned image, and deploys it to Kubernetes.

## Architecture

```text
Developer
   |
   v
GitHub Repository
   |
   v
Jenkins Pipeline
   |
   +--> Maven Build
   |
   +--> JUnit 5 Tests
   |
   +--> SonarQube Analysis
   |
   +--> Quality Gate
   |
   +--> Docker Image Build
   |
   +--> Trivy Vulnerability Scan
   |
   +--> Docker Hub Push
   |
   v
Kubernetes (Minikube)
   |
   +--> Deployment: 2 replicas
   |
   +--> Rolling Updates
   |
   +--> Readiness and Liveness Probes
   |
   v
NodePort Service
```

## Technology Stack

| Category | Technologies |
|---|---|
| Application | Java 21, Spring Boot |
| Build | Maven |
| Testing | JUnit 5 |
| CI/CD | Jenkins, Jenkinsfile |
| Code Quality | SonarQube |
| Containerization | Docker |
| Security Scanning | Trivy |
| Container Registry | Docker Hub |
| Orchestration | Kubernetes, Minikube |
| Source Control | Git, GitHub |

## Application Endpoints

| Endpoint | Description |
|---|---|
| `/` | Application home |
| `/api/health` | Health check |
| `/api/info` | Application information |
| `/api/greet?name=Vansh` | Greeting endpoint |

## CI/CD Pipeline Stages

1. **Checkout:** Fetches source code from GitHub.
2. **Build:** Compiles the Spring Boot application using Maven.
3. **Unit Tests:** Executes JUnit 5 tests.
4. **Package:** Creates the application JAR.
5. **SonarQube Analysis:** Performs static code analysis.
6. **Quality Gate:** Checks the SonarQube quality gate.
7. **Docker Build:** Builds a versioned Docker image.
8. **Trivy Scan:** Scans the image for HIGH and CRITICAL vulnerabilities.
9. **Docker Hub Push:** Publishes versioned and latest image tags.
10. **Kubernetes Deployment:** Applies Kubernetes manifests and deploys the versioned image.
11. **Rollout Verification:** Checks deployment rollout and application pods.

## Kubernetes Configuration

- Deployment: `jenkins-cicd-app`
- Container: `spring-boot-app`
- Replicas: 2
- Service: `jenkins-cicd-service`
- Service type: NodePort
- NodePort: `30081`
- Container port: `8080`
- Rolling update: `maxSurge: 1`, `maxUnavailable: 0`
- Readiness and liveness probes: `/api/health`
- Resource requests and limits configured.

## Run Locally

### Build and test

```bash
./mvnw clean package
```

### Build Docker image

```bash
docker build -t jenkins-cicd-practice:local .
```

### Start Minikube

```bash
minikube start --driver=docker
```

### Deploy to Kubernetes

```bash
kubectl apply -f k8s/
```

### Verify deployment

```bash
kubectl get deployments
kubectl get pods
kubectl get services
kubectl rollout status deployment/jenkins-cicd-app
```

### Access the application

```bash
minikube service jenkins-cicd-service
```

## Rollback

Inspect deployment history:

```bash
kubectl rollout history deployment/jenkins-cicd-app
```

Roll back to the previous revision:

```bash
kubectl rollout undo deployment/jenkins-cicd-app
```

Verify recovery:

```bash
kubectl rollout status deployment/jenkins-cicd-app
kubectl get pods
```

## Jenkins Configuration

The Jenkins pipeline uses:
- GitHub SCM integration.
- SonarQube server configuration named `SonarQube`.
- Jenkins credential ID `dockerhub-credentials` for Docker Hub authentication.
- Kubernetes configuration mounted into the Jenkins container.
- Docker socket access for image builds and publishing.

Configure credentials in Jenkins rather than committing secrets to this repository.

## Repository

GitHub: https://github.com/Vansh1812/jenkins-cicd-practice

Docker Hub: https://hub.docker.com/r/vansh1812/jenkins-cicd-practice

## Key DevOps Concepts Demonstrated

- Continuous Integration and Continuous Deployment.
- Automated unit testing.
- Static code analysis and Quality Gates.
- Docker image versioning.
- Container vulnerability scanning.
- Kubernetes Deployments and Services.
- Rolling updates and rollout verification.
- Deployment rollback and recovery.
- Jenkins credentials management.

## Future Improvements

- Slack or email build notifications.
- Kubernetes RBAC and dedicated deployment service account.
- HTTPS ingress and TLS.
- Monitoring with Prometheus and Grafana.
- Automated integration and smoke tests.

---

**Project:** Jenkins CI/CD Practice  
**Focus:** DevOps, CI/CD Automation, Containerization and Kubernetes Deployment
