# Course Registration System

## Overview

A REST-based course registration system that supports learner enrollment, waitlist management, enrollment cancellation and automatic promotion of eligible waitlisted learners.

The application uses in-memory storage and supports a single course with a fixed capacity.

## Technology Stack

- Java 21
- Spring Boot
- Gradle
- Lombok
- JUnit 5
- Mockito

## Features

- Course enrollment with capacity validation
- Duplicate enrollment prevention
- FIFO-based waitlist management
- Prerequisite eligibility validation
- Automatic waitlist promotion
- Skipping ineligible waitlisted learners
- Thread-safe service operations within a single application instance
- Global exception handling
- Automated tests

## Architecture

The application follows a layered architecture:

Controller → Service → Repository → In-memory Storage

- Controller: Handles REST API requests and responses.
- Service: Implements business rules and concurrency control.
- Repository: Manages enrollment and waitlist data.
- Entity: Represents the application domain.
- DTO: Represents enrollment requests and responses.

## Prerequisites

- JDK 21
- Git

Gradle Wrapper is included in the repository.

## Running the Application

Clone the repository and navigate to the project directory.

Build the application:

./gradlew clean build

Start the application:

./gradlew bootRun

The application runs on port 8080 by default.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/enrollments | Enroll or waitlist a learner |
| DELETE | /api/enrollments/{learnerId} | Drop enrollment and trigger promotion |
| GET | /api/enrollments | Retrieve current enrollments |
| GET | /api/waitlist | Retrieve current waitlisted learners |

## Sample Enrollment Request

POST /api/enrollments

Content-Type: application/json

json
{
"learnerId": 101,
"learnerName": "Learner 101",
"completedPrerequisites": ["JAVA", "SQL"]
}


## Sample Enrollment Response

json
{
"learnerId": 101,
"learnerName": "Learner 101",
"status": "ENROLLED",
"message": "Learner enrolled successfully"
}


## Business Rules and Assumptions

- The system supports a single course.
- Maximum course capacity is three learners and of course we can configure to extend it
- JAVA and SQL are the configured required prerequisites.
- A learner cannot have duplicate active enrollments or waitlist entries.
- When the course is full, learners are added to the waitlist.
- Learners with incomplete prerequisites may join the waitlist but cannot be enrolled until eligible.
- Waitlist promotion follows FIFO ordering.
- Ineligible learners encountered during promotion are marked as SKIPPED.
- SKIPPED is treated as a terminal waitlist status.
- Dropping an enrollment automatically triggers promotion of the next eligible learner.
- The waitlist API returns only entries with WAITING status.

## Design Decisions

### In-Memory Storage

LinkedHashMap is used for storage because it provides efficient key-based access and maintains insertion order.

Insertion order is used to preserve FIFO behaviour in the waitlist.

### Concurrency

Public service operations are synchronized to ensure that enrollment, cancellation and promotion operations do not interfere with each other within a single application instance.

### Separation of Responsibilities

Business rules are implemented in the service layer, while repositories are responsible for data storage and retrieval.

### Waitlist Status

Waitlist records are retained after promotion or skipping to preserve their history during the application lifecycle.

## Error Handling

| HTTP Status | Description |
|---|---|
| 400 | Invalid request or incomplete prerequisites |
| 404 | Enrollment not found |
| 409 | Duplicate enrollment or waitlist entry |
| 500 | Unexpected application error |

## Running Tests

Execute:

./gradlew clean test

Tests cover enrollment, capacity validation, duplicate requests, FIFO promotion, prerequisite validation, skipping ineligible learners, concurrency, repository operations and REST API responses.

Test reports are generated under:

build/reports/tests/test/index.html

## Current Limitations

- Data is stored in memory and is lost when the application restarts.
- Only a single course is supported.
- Course capacity and required prerequisites are fixed.
- Concurrency control is limited to a single application instance.
- Prerequisite information is supplied by the client and is not verified against an external system.
- Waitlist cancellation and prerequisite updates are not exposed through separate APIs.

## Future Enhancements

- Database-backed persistence
- Multiple course support
- Configurable course capacity and prerequisites
- Integration with a learner eligibility system
- Distributed concurrency control
- OpenAPI documentation

## AI Assistance

Details of AI assistance used during development are documented in AI-USAGE.md.