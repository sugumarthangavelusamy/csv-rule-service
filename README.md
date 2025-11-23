# CSV Rule Service

This service allows users to upload a CSV file containing business rules. The service parses the CSV, transforms the data into a JSON format, and publishes these rules to an external Rule System API.

## Features

- **CSV Parsing**: Reads and validates CSV files containing rule definitions.
- **Rule Transformation**: Converts flat CSV data into structured JSON objects grouped by department.
- **Rule Publishing**: Pushes rules to the external system via REST API (`PUT /rules/department/{departmentName}`).
- **Synchronization**: Automatically deletes rules for departments that are present in the external system but missing from the uploaded CSV.
- **Error Handling**: Robust handling of external API failures with custom exceptions.
- **Retry Logic**: Automatically retries failed requests (500 errors, timeouts) using Spring Retry.

## Prerequisites

- Java 17
- Maven (since the wrapper script is not included)

## Setup

1. Clone the repository.
2. Ensure you have Maven installed and available in your path.

## Configuration

The application is configured via `application.properties` (or `application.yml`). Key properties include:

- `rules.system.base-url`: The base URL of the external rule system.

## Running Tests

To run the unit and integration tests, execute:

```bash
mvn test
```

This will run:
- **Unit Tests**: Verifying service logic and error handling.
- **Integration Tests**: Verifying the full flow using WireMock to simulate the external API.

## Running the Application

To start the Spring Boot application:

```bash
mvn spring-boot:run
```

The service will start on port 8080 (default).

## API Usage

### Upload Rules

**Endpoint**: `POST /api/rules/upload`

**Consumes**: `multipart/form-data`

**Parameters**:
- `file`: The CSV file to upload.

**Example using curl**:

```bash
curl -F "file=@/path/to/rules.csv" http://localhost:8080/api/rules/upload
```

**CSV Format**:
The CSV should have the following headers:
`department,specificationName1,specificatonValue1,SpecificationOperation1,specificationName2,specificatonValue2,SpecificationOperation2,resultedValue`
