# Antigravity Development Steps

This document outlines the prompts provided by the user and the corresponding actions taken by Antigravity to build the CSV Rule Service.

## 1. Initial Project Setup (CSV Rule Upload Service)
**User Prompt:**
> CSV Rule Upload Service
> The main objective is to develop a Spring Boot RESTful API service using Groovy that allows users to upload a CSV file containing a set of rules. The service will parse the CSV, transform the data into a specified JSON format, and then make an HTTP PUT request to an external API (`http://rulessystem.com/rules/department/{departmentName}`) to store these rules. The development will be driven by a Test-Driven Development (TDD) approach.

**Actions Taken:**
- Initialized a Spring Boot project with Groovy, Web, and Spock dependencies.
- Created `CsvParserService` to parse the uploaded CSV using OpenCSV.
- Created `RuleTransformationService` to transform CSV rows into the target JSON structure (`DepartmentRules`).
- Created `RulePublisherService` to publish rules to the external API using `RestTemplate`.
- Created `CsvRuleController` to expose the upload endpoint.
- Implemented Unit and Integration tests using Spock and WireMock.

## 2. Error Handling Implementation
**User Prompt:**
> Test drive any error handling from rulesystem. make sure tested by spec and integration for any error handling.

**Actions Taken:**
- Created a custom exception `RulePublishingException`.
- Updated `RulePublisherService` to catch `RestClientException` and throw `RulePublishingException`.
- Added unit tests in `RulePublisherServiceSpec` for 4xx, 5xx, and connection errors.
- Added integration tests in `RuleServiceIntegrationSpec` to verify error propagation.

## 3. Rule Synchronization (Delete Missing Departments)
**User Prompt:**
> There is a bulk api from rulesSystem which give all department names which has rules. So we need to make call to delete rule for a department api when department is present in bulk but it is missing csv file.

**Actions Taken:**
- Updated `RulePublisherService` to:
    - Fetch all departments using `GET /rules/departments`.
    - Identify departments present in the external system but missing from the uploaded CSV.
    - Delete rules for missing departments using `DELETE /rules/department/{departmentName}`.
- Added unit tests for the synchronization logic.
- Updated `RuleServiceIntegrationSpec` to mock the bulk fetch and delete endpoints and verify the delete behavior.

## 4. Retry Logic
**User Prompt:**
> Retry rest PUT and DELETE when api returns 500 or timeout

**Actions Taken:**
- Added `spring-retry` and `spring-aspects` dependencies to `pom.xml`.
- Enabled retries in `RuleServiceApplication` using `@EnableRetry`.
- Refactored `RulePublisherService` to extract single rule publishing into `publishSingleRule`.
- Annotated `publishSingleRule`, `fetchAllDepartments`, and `deleteRulesForDepartment` with `@Retryable` (max 3 attempts, 1s delay) for `HttpServerErrorException` and `ResourceAccessException`.
- Added a new integration test `RuleServiceRetryIntegrationSpec` to verify that the service retries requests on 500 errors.

## 5. Documentation
**User Prompt:**
> create an readme.md file which explains about how to setup this project, what it is doing and how to run test

**Actions Taken:**
- Created `README.md` with sections for:
    - Project Overview
    - Features
    - Prerequisites & Setup
    - Configuration
    - Running Tests
    - Running the Application
    - API Usage (curl examples)
