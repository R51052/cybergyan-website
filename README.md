# 🚀 CyberGyan 2.0 – Official Website

**CyberGyan 2.0** is a modern, responsive web platform designed to represent the CyberGyan technology community. The website provides information about the community, upcoming events, conferences, meetups, and membership opportunities through an interactive and user-friendly interface.

The platform includes a dedicated **Admin Dashboard** that allows administrators to manage website content, handle contact submissions, and update event and conference information without directly modifying the source code.

## ✨ Key Features

- **Modern UI:** Responsive and visually appealing interface with a dark theme and modern design elements.
- **Events & Conferences:** Display and manage upcoming events, conferences, and meetups.
- **Admin Dashboard:** Secure administration panel for managing website content.
- **Event Management:** Add, update, and delete event details through the admin panel.
- **Image Upload:** Upload and manage event and conference images.
- **Contact Management:** Collect and manage messages submitted through the website.
- **Membership Integration:** Direct integration with the official CyberGyan membership application.
- **Secure Authentication:** Admin authentication and authorization using Spring Security.
- **Database Integration:** Persistent storage using MySQL and Spring Data JPA.

## 🛠️ Tech Stack

**Frontend**
- HTML5
- CSS3
- JavaScript (Vanilla JS)
- Canvas API

**Backend**
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Maven
- REST APIs

**Database**
- MySQL

**Tools**
- Visual Studio Code
- Spring Tool Suite (STS)
- Postman
- Git & GitHub

## 🏗️ Project Architecture

The application follows a layered backend architecture:

Controller → Service → Repository → Database

- **Controller Layer:** Handles incoming HTTP requests and REST API endpoints.
- **Service Layer:** Contains business logic and application operations.
- **Repository Layer:** Communicates with the database using Spring Data JPA.
- **Database Layer:** Stores website information, event details, and contact submissions.

## 📂 Project Structure

```text
CyberGyan-2.0/
│
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── script.js
│
└── cybergyanBackend/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/cybergyan/
    │   │   │   ├── controller/
    │   │   │   ├── service/
    │   │   │   ├── repository/
    │   │   │   ├── entity/
    │   │   │   └── config/
    │   │   └── resources/
    │   │       └── application.properties
    │   └── test/
    └── pom.xml
```

*Note: Adjust the folder names according to your actual repository structure.*

## ⚙️ Getting Started

### Prerequisites

- Java JDK
- Maven
- MySQL Server
- Visual Studio Code or Spring Tool Suite

### Backend Setup

1. Clone the repository.

```bash
git clone YOUR_REPOSITORY_URL
```

2. Navigate to the backend directory.

```bash
cd cybergyanBackend
```

3. Configure your MySQL database and application environment variables.

4. Build and run the Spring Boot application.

```bash
mvn clean install
mvn spring-boot:run
```

The backend will run at:

`http://localhost:8080`

### Frontend Setup

1. Open the frontend folder.
2. Launch `index.html` using Live Server.
3. Ensure the Spring Boot backend is running.

## 🔐 Admin Panel

The Admin Panel provides administrative access to website management features, including:

- Overview dashboard
- Contact submission management
- Event and conference management
- Event image uploads
- Membership application integration

Access to administrative features is protected through Spring Security.

## 🎯 Project Objective

The primary objective of CyberGyan 2.0 is to establish a centralized digital platform for the CyberGyan community, making it easier to showcase activities, communicate with visitors, publish events, and manage website content efficiently.

## 👨‍💻 Contributors

Contributions, suggestions, and improvements are welcome!

## 📄 License

This project is developed for the CyberGyan community. Licensing and usage permissions are subject to the project's ownership and authorization.

---

**Built with ❤️ for the CyberGyan Community.**
