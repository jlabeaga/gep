@testData
Feature: Weekly timesheets
  Employees log the hours of each week to their projects, activities or vacation and submit them.
  Managers approve them (taking a snapshot of rates and costs), reject them or mark them as invoiced.

  Background:
    Given I am logged in as "employee@gep.example"
    And I send a GET request to "/api/employees/me/assignments"
    And I save the response field "$[?(@.projectCode == 'BANK-CORE')].projectId" as "bankCore"

  Scenario: A week goes from draft to invoiced
    When I send a PUT request to "/api/timesheets/mine/2030-01-07" with body:
      """
      {"lines": [
        {"type": "PROJECT", "projectId": {bankCore},
         "entries": [{"date": "2030-01-07", "hours": 8}, {"date": "2030-01-08", "hours": 7.5}]},
        {"type": "VACATION", "entries": [{"date": "2030-01-11", "hours": 8}]}
      ]}
      """
    Then the response status is 200
    And the response field "$.status" is "DRAFT"
    And the response field "$.totalHours" is "23.5"
    And the response field "$.lines[0].projectCode" is "BANK-CORE"
    And I save the response field "$.version" as "version"
    When I send a POST request to "/api/timesheets/mine/2030-01-07/submit" with body:
      """
      {"version": {version}}
      """
    Then the response status is 200
    And the response field "$.status" is "SUBMITTED"
    And the response field "$.editable" is "false"
    And I save the response field "$.id" as "timesheetId"
    And I save the response field "$.version" as "version"
    Given I am logged in as "manager@gep.example"
    When I send a POST request to "/api/timesheets/{timesheetId}/approve" with body:
      """
      {"version": {version}}
      """
    Then the response status is 200
    And the response field "$.status" is "APPROVED"
    And the response field "$.lines[0].hourlyRate" is "60.5"
    And the response field "$.lines[0].hourlyCost" is "38.0"
    And I save the response field "$.version" as "version"
    When I send a POST request to "/api/timesheets/{timesheetId}/invoice" with body:
      """
      {"version": {version}}
      """
    Then the response status is 200
    And the response field "$.status" is "INVOICED"
    Given I am logged in as "employee@gep.example"
    When I send a DELETE request to "/api/timesheets/mine/2030-01-07"
    Then the response status is 422
    And the response field "$.code" is "TIMESHEET_NOT_EDITABLE"

  Scenario: Hours can only go to assigned projects
    Given I am logged in as "admin@gep.example"
    And I send a GET request to "/api/projects?search=energy"
    And I save the response field "$.content[0].id" as "energy"
    Given I am logged in as "employee@gep.example"
    When I send a PUT request to "/api/timesheets/mine/2030-01-14" with body:
      """
      {"lines": [{"type": "PROJECT", "projectId": {energy}, "entries": [{"date": "2030-01-14", "hours": 8}]}]}
      """
    Then the response status is 422
    And the response field "$.code" is "TIMESHEET_PROJECT_NOT_ASSIGNED"

  Scenario: No more than 12 hours a day
    When I send a PUT request to "/api/timesheets/mine/2030-01-14" with body:
      """
      {"lines": [
        {"type": "PROJECT", "projectId": {bankCore}, "entries": [{"date": "2030-01-15", "hours": 9}]},
        {"type": "VACATION", "entries": [{"date": "2030-01-15", "hours": 4}]}
      ]}
      """
    Then the response status is 422
    And the response field "$.code" is "TIMESHEET_DAY_LIMIT_EXCEEDED"

  Scenario: A rejected week shows the reason and can be discarded
    When I send a PUT request to "/api/timesheets/mine/2030-01-21" with body:
      """
      {"lines": [{"type": "VACATION", "entries": [{"date": "2030-01-21", "hours": 8}]}]}
      """
    And I save the response field "$.version" as "version"
    And I send a POST request to "/api/timesheets/mine/2030-01-21/submit" with body:
      """
      {"version": {version}}
      """
    And I save the response field "$.id" as "timesheetId"
    And I save the response field "$.version" as "version"
    Given I am logged in as "manager@gep.example"
    When I send a POST request to "/api/timesheets/{timesheetId}/reject" with body:
      """
      {"reason": "Vacation must be requested first", "version": {version}}
      """
    Then the response status is 200
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/timesheets/mine/2030-01-21"
    Then the response field "$.status" is "REJECTED"
    And the response field "$.rejectionReason" is "Vacation must be requested first"
    When I send a DELETE request to "/api/timesheets/mine/2030-01-21"
    Then the response status is 204
    When I send a GET request to "/api/timesheets/mine/2030-01-21"
    Then the response field "$.status" is "DRAFT"
    And the response field "$.id" is "null"

  Scenario: A week cannot be approved without a rate for the employee's job role
    Given I am logged in as "manager@gep.example"
    And I send a GET request to "/api/employees?search=paula diaz"
    And I save the response field "$.content[0].id" as "paula"
    When I send a GET request to "/api/timesheets?employeeId={paula}&status=SUBMITTED"
    Then the response status is 200
    And I save the response field "$.content[0].id" as "timesheetId"
    And I save the response field "$.content[0].version" as "version"
    When I send a POST request to "/api/timesheets/{timesheetId}/approve" with body:
      """
      {"version": {version}}
      """
    Then the response status is 422
    And the response field "$.code" is "TIMESHEET_RATE_MISSING"

  Scenario: Only managers review timesheets
    When I send a GET request to "/api/timesheets?status=SUBMITTED"
    Then the response status is 403
