@testData
Feature: Projects and assignments
  Administrators create projects with an hourly rate per job role.
  Managers assign employees to projects; employees can only log hours to their assigned projects.

  Background:
    Given I am logged in as "admin@gep.example"
    And I send a GET request to "/api/clients"
    And I save the response field "$[?(@.taxId == 'A73015463')].id" as "clientId"

  Scenario: An administrator creates a project with its rates
    When I send a POST request to "/api/projects" with body:
      """
      {"code": "test-erp", "name": "ERP rollout", "clientId": {clientId}, "startDate": "2026-01-01",
       "rates": [{"jobRole": "PM", "hourlyRate": 85}, {"jobRole": "DEV_SENIOR", "hourlyRate": 57.5}]}
      """
    Then the response status is 201
    And the response field "$.code" is "TEST-ERP"
    And the response field "$.clientName" is "Supermercados Ebro S.A."
    And the response field "$.endDate" is "null"
    And the response field "$.rates.length()" is "2"

  Scenario: A project cannot have two rates for the same job role
    When I send a POST request to "/api/projects" with body:
      """
      {"code": "TEST-DUP", "name": "Duplicated rate", "clientId": {clientId}, "startDate": "2026-01-01",
       "rates": [{"jobRole": "PM", "hourlyRate": 85}, {"jobRole": "PM", "hourlyRate": 90}]}
      """
    Then the response status is 400
    And the response field "$.code" is "INVALID_ARGUMENT"

  Scenario: Managers browse projects but cannot create them
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/projects?search=bank"
    Then the response status is 200
    And the response field "$.totalElements" is "2"
    When I send a POST request to "/api/projects" with body:
      """
      {"code": "TEST-NO", "name": "Not allowed", "clientId": {clientId}, "startDate": "2026-01-01", "rates": []}
      """
    Then the response status is 403

  Scenario: A manager assigns an employee and the rules are enforced
    When I send a POST request to "/api/projects" with body:
      """
      {"code": "TEST-ASSIGN", "name": "Assignments", "clientId": {clientId}, "startDate": "2026-01-01",
       "endDate": "2026-06-30", "rates": []}
      """
    And I save the response field "$.id" as "projectId"
    And I send a GET request to "/api/employees?search=javier"
    And I save the response field "$.content[0].id" as "javierId"
    Given I am logged in as "manager@gep.example"
    When I send a POST request to "/api/projects/{projectId}/assignments" with body:
      """
      {"employeeId": {javierId}, "startDate": "2026-02-01", "endDate": "2026-03-31"}
      """
    Then the response status is 201
    And the response field "$.employeeName" is "Javier Martín"
    And I save the response field "$.id" as "assignmentId"
    When I send a POST request to "/api/projects/{projectId}/assignments" with body:
      """
      {"employeeId": {javierId}, "startDate": "2026-03-01", "endDate": "2026-04-30"}
      """
    Then the response status is 422
    And the response field "$.code" is "ASSIGNMENT_OVERLAPS"
    When I send a POST request to "/api/projects/{projectId}/assignments" with body:
      """
      {"employeeId": {javierId}, "startDate": "2026-05-01"}
      """
    Then the response status is 422
    And the response field "$.code" is "ASSIGNMENT_OUTSIDE_PROJECT_PERIOD"
    When I send a DELETE request to "/api/projects/{projectId}/assignments/{assignmentId}"
    Then the response status is 204

  Scenario: Inactive employees cannot be assigned
    When I send a GET request to "/api/employees?search=castillo&active=false"
    And I save the response field "$.content[0].id" as "marioId"
    And I send a GET request to "/api/projects?search=core"
    And I save the response field "$.content[0].id" as "coreId"
    And I send a POST request to "/api/projects/{coreId}/assignments" with body:
      """
      {"employeeId": {marioId}, "startDate": "2026-02-01"}
      """
    Then the response status is 422
    And the response field "$.code" is "EMPLOYEE_INACTIVE"

  Scenario: An employee reads their own assignments
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/employees/me/assignments"
    Then the response status is 200
    And the response list has an element whose "projectCode" is "BANK-CORE"
    And the response list has an element whose "projectCode" is "HEALTH-EHR"
