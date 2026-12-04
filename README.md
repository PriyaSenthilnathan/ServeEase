# ServeEase

**A Home Services Marketplace**

ServeEase is a web-based home services marketplace that connects customers with service providers. It allows users to explore service categories, find providers, book services, and manage their bookings through a single platform.

## Features

- **User Authentication:** Secure registration and login with role-based access.
- **Service Discovery:** Browse service categories and search for service providers.
- **Service Booking:** View provider availability, select time slots, and book services.
- **Booking Management:** View and cancel bookings.
- **Provider Management:** Manage provider profiles and availability.
- **Admin Dashboard:** Manage users, providers, categories, bookings, and knowledge documents.
- **AI Assistant:** Ask questions and receive answers based on uploaded knowledge documents using Retrieval-Augmented Generation (RAG).

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, JavaScript, Axios, Context API, CSS |
| Backend | Java 21, Spring Boot 4.1.3, Spring Security |
| Database | MongoDB Atlas |
| Authentication | JWT |
| AI Integration | Retrieval-Augmented Generation (RAG), MongoDB Atlas Vector Search |
| Build Tool | Maven |

## Project Structure

```text
ServeEase/
├── backend/
│   └── serveease/
│       ├── src/
│       └── pom.xml
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── context/
│   │   ├── services/
│   │   ├── styles/
│   │   ├── App.jsx
│   │   └── main.jsx
│   └── package.json
│
└── README.md
```

## Application Setup

### Prerequisites

- Java 21
- Node.js and npm
- MongoDB Atlas account
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/PriyaSenthilnathan/ServeEase.git
cd ServeEase
```

### 2. Configure the Backend

Configure the MongoDB connection using the `MONGODB_URI` environment variable or the application's configuration.

Navigate to the backend directory:

```bash
cd backend/serveease
```

Start the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### 3. Configure the Frontend

Open a separate terminal and navigate to the frontend directory:

```bash
cd frontend
npm install
npm run dev
```

Open the local URL provided by Vite to access the application.

## API Overview

| Module | Description |
|---|---|
| Authentication | User registration, login, and profile retrieval |
| Categories | Retrieve and manage service categories |
| Providers | Browse providers and manage availability |
| Bookings | Create, retrieve, and cancel bookings |
| Administration | Manage users, providers, categories, and bookings |
| AI Assistant | Document upload and knowledge-based question answering |

## AI Knowledge Assistant

ServeEase includes a document-based AI assistant powered by Retrieval-Augmented Generation (RAG).

- Supports PDF, DOCX, and TXT documents.
- Extracts and processes document content.
- Stores searchable document chunks using MongoDB Atlas Vector Search.
- Retrieves relevant information to answer user questions.
- Provides source references with generated answers.

## Project Status

The backend and frontend implementations are developed in phases. The application includes authentication, service discovery, booking management, provider availability, administration, and AI-assisted document retrieval.

## Author

**Priyadarshini Senthilnathan**

