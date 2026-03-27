# Peer Skill Exchange

I built this project after noticing a simple problem in college — a lot of students have useful skills, but there’s no easy way to share or learn from each other.
This platform allows students to teach what they know and learn from their peers without any cost.

---

## Features

* User registration and login using JWT-based authentication
* Create a profile with skills you want to teach and skills you want to learn
* Matching system that connects users based on common interests
* Send requests for learning sessions (online or offline)
* Track your sessions (pending, upcoming, completed)

---

## My Approach

* I used Spring Boot to build the backend and structured the APIs in a simple way
* Implemented JWT authentication to handle secure login and user sessions
* Wrote SQL queries using joins to match users based on their skills
* Kept the frontend simple using HTML, CSS, and JavaScript so I could focus more on backend logic

---

## Tech Stack

* Java 17, Spring Boot
* Spring Security and JWT (for authentication)
* MySQL (for database and queries)
* HTML, CSS, JavaScript

---

## Getting Started

### Prerequisites

* Java 17+
* Maven
* MySQL

---

### Setup

#### 1. Database

* Make sure MySQL is running
* Create a database:

```sql
CREATE DATABASE peerskill;
```

* Update your database username and password in:

```
peer-skill-exchange-backend/src/main/resources/application.properties
```

---

#### 2. Run Backend

```
cd peer-skill-exchange-backend
mvn clean package
java -jar target/peer-skill-exchange-0.0.1-SNAPSHOT.jar
```

(Optional) Add sample data:

```
mysql -u [your_user] -p peerskill < src/main/resources/seed.sql
```

---

#### 3. Run Frontend

Just open:

```
peer-skill-exchange-frontend/index.html
```

in your browser.

---

## What I Learned

* How to build a backend using Spring Boot
* Implementing authentication using JWT
* Writing SQL queries for real use cases like matching users
* Connecting frontend with backend and handling data flow
* Debugging issues when things don’t work as expected

---

## Challenges Faced

* Writing the matching logic was a bit tricky at first, especially getting correct results using SQL joins
* Implementing JWT authentication properly took some trial and error
* Managing data flow between frontend and backend required careful debugging

---

## Future Improvements

* Add chat feature between users
* Add video call support for online sessions
* Deploy the project so it can be used by others

---

## Author

* Saloni Khemka
