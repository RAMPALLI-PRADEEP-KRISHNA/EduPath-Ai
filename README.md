# 🎓 EduPath AI

> **An AI-inspired Career Guidance & Student Assessment Platform built using Java Spring Boot and React.**

EduPath AI is a full-stack web application designed to help students identify suitable academic streams and career paths through a structured multi-dimensional assessment rather than relying solely on examination marks.

The platform evaluates students across multiple dimensions such as aptitude, interests, personality, comfort vs performance, and situational decision-making to generate personalized career recommendations and a comprehensive Student DNA Report.

---

# 📌 Features

## 🔐 Authentication

* Secure User Registration
* User Login
* JWT Authentication
* Password Encryption
* Protected REST APIs
* Role-based Security using Spring Security

---

## 👤 Student Profile

* Create Student Profile
* Update Personal Information
* Manage Academic Details
* Profile Dashboard

---

## 📝 Assessment Engine

The assessment consists of **63 carefully structured questions** across multiple categories.

| Category                    | Questions |
| --------------------------- | --------: |
| Aptitude                    |        12 |
| Interest                    |        14 |
| Personality (RIASEC)        |        12 |
| Comfort vs Performance      |         9 |
| Situational Decision Making |         8 |
| Mental Readiness            |         4 |
| Parent Pressure             |         4 |
| **Total**                   |    **63** |

---

## 📊 Dashboard

* Student Overview
* Assessment Summary
* Performance Analytics
* Interactive Charts
* Progress Tracking

---

## 🎯 Recommendation Engine

Current Version (V1)

* Rule-Based Recommendation System
* Career Suggestions
* Stream Recommendations
* Recommendation Summary
* Student Profile Analysis

Future versions are planned to explore machine learning-based recommendation models.

---

## 📄 Student DNA Report

After completing the assessment, students receive a personalized report containing:

* Student Profile
* Assessment Summary
* Category Scores
* Career Recommendations
* Performance Charts
* Recommendation Analysis

---

# 🏗️ System Architecture

```
Student
    │
    ▼
Authentication
    │
    ▼
Student Profile
    │
    ▼
Assessment Engine
    │
    ▼
Score Calculation
    │
    ▼
Recommendation Engine
    │
    ▼
Dashboard
    │
    ▼
Student DNA Report
```

---

# 🛠 Tech Stack

## Backend

* Java 21
* Spring Boot 3
* Spring Security
* JWT Authentication
* Spring Data JPA
* MySQL
* Maven

---

## Frontend

* React
* Vite
* Tailwind CSS
* Axios
* React Router
* Recharts

---

## Database

* MySQL
* JPA/Hibernate
* Relational Database Design

---

# 📂 Project Structure

```
EduPath-AI
│
├── backend
│   ├── controller
│   ├── service
│   ├── repository
│   ├── entity
│   ├── security
│   ├── dto
│   └── config
│
├── frontend
│   ├── components
│   ├── pages
│   ├── services
│   ├── hooks
│   ├── layouts
│   └── assets
│
└── README.md
```

---

# 🚀 Core Modules

* Authentication Module
* Student Management
* Assessment Engine
* Question Management
* Quiz Session Management
* Recommendation Engine
* Dashboard
* Student DNA Report
* Analytics

---

# 🔄 Application Flow

```
Register
      │
      ▼
Login
      │
      ▼
Complete Student Profile
      │
      ▼
Start Assessment
      │
      ▼
Answer Questions
      │
      ▼
Submit Assessment
      │
      ▼
Score Calculation
      │
      ▼
Career Recommendation
      │
      ▼
Dashboard
      │
      ▼
Student DNA Report
```

---

# ✅ Implemented Features

* Secure JWT Authentication
* Spring Security
* Student Profile Management
* Assessment Engine
* Question Management
* Quiz Session Tracking
* Dashboard Analytics
* Rule-Based Recommendation Engine
* Student DNA Report
* REST APIs
* Responsive User Interface

---

# 📈 Current Project Status

| Module                | Status                  |
| --------------------- | ----------------------- |
| Authentication        | ✅ Complete              |
| Student Module        | ✅ Complete              |
| Assessment Engine     | ✅ Complete              |
| Dashboard             | ✅ Complete              |
| Recommendation Engine | ✅ Complete (Rule-Based) |
| Student DNA Report    | ✅ Complete              |
| Database              | ✅ Complete              |
| REST APIs             | ✅ Complete              |
| Frontend              | ✅ Complete              |
| Testing               | 🔄 In Progress          |
| Deployment            | ⏳ Planned               |

---

# 🎯 Future Improvements

* Machine Learning Recommendation Engine
* Enhanced Recommendation Accuracy
* Performance Optimization
* Advanced Analytics Dashboard
* Recommendation Explainability
* Improved Assessment Validation
* Cloud Deployment
* Admin Dashboard
* Email Notifications
* Multi-language Support

---

# 📸 Screenshots

> Add screenshots of the following pages here:

* Login
* Registration
* Dashboard
* Assessment
* Recommendation Page
* Student DNA Report
* Analytics Dashboard

---

# ▶️ Demo

Add your demo video or GIF here after uploading it.

---

# 🧪 How to Run

## Backend

```bash
cd backend

mvn clean install

mvn spring-boot:run
```

---

## Frontend

```bash
cd frontend

npm install

npm run dev
```

---

# 🤝 Contributing

Contributions, suggestions, and feedback are always welcome.

Feel free to fork this repository and submit a pull request.

---

# 👨‍💻 Developer

**Pradeep Krishna**

B.Tech Computer Science Engineering

Java Full Stack Developer

---

## ⭐ If you found this project interesting, consider giving it a Star!
