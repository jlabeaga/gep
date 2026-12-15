@testData
Feature: Employees
  Managers browse the employees; administrators hire and maintain them.
  Employees are never deleted (their timesheets must remain): they are deactivated.

  Scenario: A manager searches employees by several words
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/employees?search=marta lopez"
    Then the response status is 200
    And the response field "$.totalElements" is "1"
    And the response field "$.content[0].fullName" is "Marta López"
    And the response field "$.content[0].departmentName" is "Software Development"

  Scenario: The list is paginated and sorted
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/employees?page=1&size=5&sort=hourlyCost&direction=DESC"
    Then the response status is 200
    And the response field "$.page" is "1"
    And the response field "$.content.length()" is "5"
    And the response field "$.totalPages" is "7"

  Scenario: Employees cannot browse other employees
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/employees"
    Then the response status is 403

  Scenario: Every user can read their own employee record
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/employees/me"
    Then the response status is 200
    And the response field "$.email" is "marta.lopez@gep.example"
    And the response field "$.jobRole" is "DEV_SENIOR"

  Scenario: An administrator hires an employee and then deactivates them
    Given I am logged in as "admin@gep.example"
    When I send a GET request to "/api/departments"
    And I save the response field "$[?(@.code == 'QA')].id" as "qaId"
    And I send a POST request to "/api/employees" with body:
      """
      {"firstName": "Test", "lastName": "Hire", "nationalId": "x1234567l", "email": "Test.Hire@gep.example",
       "jobRole": "QA_JUNIOR", "departmentId": {qaId}, "hourlyCost": 21.5, "hireDate": "2026-01-12"}
      """
    Then the response status is 201
    And the response field "$.nationalId" is "X1234567L"
    And the response field "$.email" is "test.hire@gep.example"
    And the response field "$.active" is "true"
    And I save the response field "$.id" as "id"
    When I send a POST request to "/api/employees/{id}/deactivate" with body:
      """
      {}
      """
    Then the response status is 200
    And the response field "$.active" is "false"

  Scenario Outline: The email availability check backs the form's async validator
    Given I am logged in as "admin@gep.example"
    When I send a GET request to "/api/employees/email-availability?email=<email>"
    Then the response status is 200
    And the response field "$.available" is "<available>"

    Examples:
      | email                   | available |
      | marta.lopez@gep.example | false     |
      | nobody@gep.example      | true      |

  Scenario Outline: Invalid or repeated data is rejected
    Given I am logged in as "admin@gep.example"
    When I send a GET request to "/api/departments"
    And I save the response field "$[0].id" as "departmentId"
    And I send a POST request to "/api/employees" with body:
      """
      {"firstName": "Test", "lastName": "Invalid", "nationalId": "<nationalId>", "email": "<email>",
       "jobRole": "PM", "departmentId": {departmentId}, "hourlyCost": 40, "hireDate": "2026-01-12"}
      """
    Then the response status is <status>
    And the response field "$.code" is "<code>"

    Examples:
      | nationalId | email                   | status | code                            |
      | 12345678A  | test.dni@gep.example    | 400    | INVALID_ARGUMENT                |
      | 12345678Z  | marta.lopez@gep.example | 409    | EMPLOYEE_EMAIL_DUPLICATED       |
      | 87654313W  | test.dup@gep.example    | 409    | EMPLOYEE_NATIONAL_ID_DUPLICATED |
