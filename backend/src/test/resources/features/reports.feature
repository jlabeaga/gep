Feature: Reports and dashboards
  Managers analyse the approved hours of a period; everybody sees their own dashboard.

  Scenario Outline: Hours of a period by <grouping>
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/reports/hours?groupBy=<grouping>&from=2026-09-01&to=2026-12-31"
    Then the response status is 200
    And the response list has an element whose "code" is "<code>"

    Examples:
      | grouping   | code      |
      | PROJECT    | BANK-CORE |
      | CLIENT     | A58102344 |
      | DEPARTMENT | DEV       |

  Scenario: Profitability per project
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/reports/profitability?from=2026-09-01&to=2026-12-31"
    Then the response status is 200
    And the response list has an element whose "code" is "HEALTH-EHR"

  Scenario: A report period cannot end before it starts
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/reports/profitability?from=2026-12-31&to=2026-09-01"
    Then the response status is 400

  Scenario: Employees have their own dashboard but no reports
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/dashboard/me"
    Then the response status is 200
    And the response field "$.weeks.length()" is "12"
    When I send a GET request to "/api/dashboard/team"
    Then the response status is 403
    When I send a GET request to "/api/reports/hours?groupBy=PROJECT&from=2026-09-01&to=2026-12-31"
    Then the response status is 403

  Scenario: Managers see the company counters
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/dashboard/team"
    Then the response status is 200
    And the response field "$.activeEmployees" is "30"
