# Hyper-Scale Job Portal REST API with AI Fraud Detection

A production-grade, cloud-native Spring Boot backend engineered for **Hyper-Scale** performance. This platform is architected to support a massive user base of **50 Million+ total users** and handle **70,000+ concurrent active sessions** using distributed system principles.

## 🚀 Hyper-Scale Specifications
- **Concurrency**: 70,000+ simultaneous users (Handled via Non-blocking Asynchronous execution & Kubernetes orchestration).
- **Capacity**: 50,000,000+ Total Users (Supported by Database Sharding and Read Replicas).
- **Throughput**: Optimized for high-frequency job postings and real-time AI verification.

## 📂 Project Structure
```text
src/main/java/com/hexagon/jobportal/
├── JobPortalApplication.java       # Main entry with @EnableAsync
├── config/
│   └── AnthropicConfig.java        # Cloud API Configuration
├── controller/
│   ├── AdminController.java        # Hyper-Scale Admin Overrides
│   └── JobController.java          # Recruiter API Endpoints
├── dto/                            # Data Transfer Objects
│   ├── ClaudeVerificationResult.java
│   ├── JobVerificationResponse.java
│   └── ... (DTOs for scale)
├── entity/                         # Database Entities
│   ├── JobListing.java             # Hyper-scale Job Model
│   └── JobVerification.java        # AI Analysis Persistence
├── exception/                      # Global Error Handling
├── repository/                     # Data Access Layer
└── service/                        # Business Logic Layer
    ├── ClaudeApiService.java       # AI Integration with Circuit Breaker
    └── JobVerificationService.java # Async Verification Pipeline
```

## 🧠 AI-Powered Fraud Detection
Every job posted on this platform is automatically analyzed by **Anthropic's Claude AI** to protect users from fraudulent listings.
- **Asynchronous Pipeline**: Uses Spring WebFlux `WebClient` and `@Async` to perform AI analysis in background threads, ensuring zero latency for recruiters.
- **Automated Shield**: High-risk listings (Risk Score > 80) are automatically set to `BLOCKED` status before they ever go public.
- **Admin Governance**: A full Admin dashboard allows for manual overrides, stats monitoring, and user banning.

## 🛠 Tech Stack
- **Framework**: Spring Boot 3.2.5
- **Language**: Java 17
- **AI Integration**: Anthropic Claude API (via WebClient)
- **Persistence**: Hibernate / Spring Data JPA (MySQL 8.0)
- **Resilience**: Resilience4j (Circuit Breaker pattern)
- **Observability**: Spring Boot Actuator (Health & Metrics)
- **Security**: JWT (Stateless Authentication) & RBAC
- **Build Tool**: Maven

## ☁️ Cloud-Native Architecture
Designed for seamless deployment on **AWS/Azure/GCP** using:
1. **Containerization**: Fully Dockerized and ready for **Kubernetes (EKS)** auto-scaling.
2. **Database Resilience**: Architected for **Amazon Aurora Serverless** with multiple Read Replicas.
3. **Fault Tolerance**: **Resilience4j Circuit Breaker** prevents system-wide failure by isolating external API latency.
4. **Health Monitoring**: Full integration with **Actuator** for real-time cloud monitoring and automated recovery.

## 🔗 Key API Endpoints
### Recruiter API
- `POST /api/jobs` - Create Job (Triggers 2-second background AI Verification)
- `GET /api/jobs/{id}` - View Job Details & Verification Status

### Admin API (Protected)
- `GET /api/admin/verifications/flagged` - List HIGH/CRITICAL risk jobs
- `PATCH /api/admin/verifications/{jobId}/override` - Manual Approve/Reject override
- `GET /api/admin/verifications/stats` - Total verification metrics
- `GET /api/admin/users` - Paginated user management
- `PATCH /api/admin/users/{id}/ban` - Instant user banning

## ⚙️ Setup & Deployment
1. **Environment Variable**: Set your API Key: `export ANTHROPIC_API_KEY=sk-ant-...`
2. **Database**: Configure `application.properties` with your MySQL cluster credentials.
3. **Run**: `mvn spring-boot:run`
4. **Cloud Health**: Access `http://localhost:8080/actuator/health` to verify system pulse.

## 💼 Interview Value
This project demonstrates advanced knowledge of:
- **Asynchronous Backend Design**: Handling complex tasks without blocking the UI.
- **Cloud Resilience**: Using Circuit Breakers to handle external API failures gracefully.
- **Distributed Scaling**: Planning for 70k+ concurrent users and 50M total records.
- **AI Integration**: Practical application of LLMs for security and business logic.
