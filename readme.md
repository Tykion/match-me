# match-me web

This is a full-stack recommendation application, to connect users based on their profile information.

## Key specifications/features
- Spring boot backend
- PostgreSQL + PostGIS
- React + Vite frontend
- Security using JWT authentication
- Real time WebSocket chatting, online status indicator and notifications
- Choose who you want to connect with
- Match recommendations based on:
  - biographical data
  - personal interests and preferences
  - coordinate based location
- Database populator with random users and deletion

## Getting started

### Prerequisites
- Java 21
- Maven
- PostgreSQL
- Node.js

### Installation

```
git clone https://gitea.kood.tech/romangadjak/match-me.git
cd match-me/frontend/
npm install
```

Set up a Postgres user and database and install PostGIS extension

In ```./backend/src/main/resources/application.properties```
set:
- spring.datasource.url=jdbc:postgresql://localhost:{port (default 5432)}/{db name}
- spring.datasource.username={your db user username}
- spring.datasource.password={your db user password}

### Running

#### Backend
./backend
``mvn spring-boot:run``

or from your IDE

#### Frontend
./frontend
``npm run dev``

### Usage

Navigate to http://localhost:5173/

#### Tools

- Populate the app with random users  
``POST http://localhost:8080/api/test_data`` and number of users in the body

- Delete all user related data  
``DELETE http://localhost:8080/api/test_data``

- Delete all user related tables  
``DELETE http://localhost:8080/api/test_data/tables``

