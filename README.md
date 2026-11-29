# First Java CRUD REST

A web-based Student Management System built with Java, Spring Boot, and Vaadin. It provides a graphical interface and REST API for managing student records using CRUD operations.

## Student Information

- **Student ID:** 72958
- **Partner Student ID:** 73498

## Features

- Create, read, update, and delete student records through the Vaadin interface.
- Manage student records through REST API endpoints.
- Filter students by name.
- Validate student input.
- Retrieve application information.
- Retrieve dynamic student statistics.

## Technologies Used

- Java
- Spring Boot
- Vaadin
- Maven

## Requirements

- Java Development Kit (JDK)
- Maven Wrapper included in this repository

## How to Run

1. Clone or download this repository.
2. Open a terminal in the project directory.
3. Run the application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

4. Open the application:

http://localhost:8080/

To stop the application, press `Ctrl + C`.

## REST API

Student records are stored in shared in-memory storage used by both the Vaadin interface and REST API. Data is reset when the application restarts.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/students` | List all students |
| GET | `/api/students?name=John` | Filter students by name |
| GET | `/api/students/{id}` | Get a student by ID |
| POST | `/api/students` | Create a student; returns `201 Created` |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student; returns `204 No Content` |
| GET | `/api/info` | Get application information |
| GET | `/api/customers/statistics` | Get total student count and contributor ID |

Successful reads and writes return JSON, except successful DELETE requests, which return `204 No Content`.

Student requests require nonblank `name`, `email`, and `major` fields. Email must have a valid basic email format. Invalid input returns `400 Bad Request`. Requests for nonexistent student IDs return `404 Not Found`.

### Example POST Request

```http
POST /api/students
Content-Type: application/json
```

```json
{
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "major": "Computer Science"
}
```

Example response:

```json
{
  "id": 3,
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "major": "Computer Science"
}
```

### Application Information

`GET /api/info` returns:

```json
{
  "applicationName": "First Java CRUD REST",
  "studentId": 72958,
  "version": "1.0.0"
}
```

### Statistics

`GET /api/customers/statistics` returns the total number of students in the shared data and the partner's student ID.

```json
{
  "totalCustomers": 2,
  "contributorStudentId": "73498"
}
```

The total is calculated dynamically from the current student records.

## Screenshots

Screenshots documenting the application and REST API tests are available in the `doc` directory.

### Application

- [Application Running](doc/App_running.png)
- [Startup Logs](doc/startup-logs.png)

### GUI CRUD

- [Create Student](doc/create.png)
- [Update Student](doc/update.png)
- [Delete Student](doc/delete.png)

### REST API Tests

- [GET Students](doc/get-students.png)
- [POST Create](doc/post-create.png)
- [PUT Update](doc/put-update.png)
- [DELETE Result](doc/delete-result.png)
- [Filtering](doc/filtering-endpoint.png)
- [404 Error](doc/error-404.png)
- [Application Info](doc/api-info.png)
- [Statistics](doc/statistics-endpoint.png)

## Git Collaboration

- Partner's pull request to this repository: **Add PR link after merge**
- My pull request to partner's repository: **Add PR link after merge**

## Git Commit History

The `doc/commit-history.png` screenshot documents the project's Git commit history.