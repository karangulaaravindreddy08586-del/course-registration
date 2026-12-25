# AI Usage Disclosure

## AI Tool Used

OpenAI ChatGPT

## Purpose

ChatGPT was used as an AI-assisted development tool during the design, implementation and documentation of the Course Registration System.

## Areas of Assistance

AI assistance included:

- Understanding and breaking down the assessment requirements.
- Discussing the domain model and layered architecture.
- Evaluating data structures for in-memory enrollment and FIFO waitlist management.
- Generating and refining entity, DTO and repository code.
- Generating service-layer implementations for enrollment, cancellation and automatic waitlist promotion.
- Discussing concurrency control and thread safety.
- Generating global exception handling code.
- Generating JUnit and Mockito test cases.
- Troubleshooting Git and Gradle-related issues.
- Reconstructing implementation code following a local Git-related issue.
- Drafting project documentation.

## Developer Responsibilities

The developer is responsible for reviewing the generated implementation, validating it against the assessment requirements, executing the automated tests and ensuring that the submitted solution behaves as expected.

AI-generated suggestions and code require independent verification before submission.

## Design Decisions

The implementation uses a single-course model, in-memory repositories, FIFO waitlist ordering and synchronized service operations.

These decisions were developed through discussions with ChatGPT and are documented in the project README.

## Accountability

The developer retains responsibility for the correctness, maintainability and final submission of the application.