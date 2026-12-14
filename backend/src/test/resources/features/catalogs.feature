@catalogData
Feature: Catalogs
  Departments, sectors and activities are small "code + name" catalogs.
  Every user can read them because forms need them; only administrators can change them.

  Scenario: Any user lists the departments ordered by name
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/departments"
    Then the response status is 200
    And the response field "$[0].name" is "Business Consulting"
    And the response list has an element whose "code" is "QA"

  Scenario Outline: Only administrators change catalogs
    Given I am logged in as "<user>"
    When I send a POST request to "/api/<catalog>" with body:
      """
      {"code": "test_<catalog>", "name": "Test entry"}
      """
    Then the response status is <status>

    Examples:
      | user                | catalog     | status |
      | employee@gep.example | departments | 403    |
      | manager@gep.example | sectors     | 403    |
      | admin@gep.example   | departments | 201    |
      | admin@gep.example   | sectors     | 201    |
      | admin@gep.example   | activities  | 201    |

  Scenario: An administrator creates, renames and deletes a department
    Given I am logged in as "admin@gep.example"
    When I send a POST request to "/api/departments" with body:
      """
      {"code": "test-data", "name": "Data"}
      """
    Then the response status is 201
    And the response field "$.code" is "TEST-DATA"
    And I save the response field "$.id" as "id"
    When I send a PUT request to "/api/departments/{id}" with body:
      """
      {"code": "TEST-DATA", "name": "Data & AI", "version": 0}
      """
    Then the response status is 200
    And the response field "$.name" is "Data & AI"
    And the response field "$.version" is "1"
    When I send a DELETE request to "/api/departments/{id}"
    Then the response status is 204
    When I send a GET request to "/api/departments/{id}"
    Then the response status is 404

  Scenario: Saving an outdated copy is rejected (optimistic locking)
    Given I am logged in as "admin@gep.example"
    When I send a POST request to "/api/activities" with body:
      """
      {"code": "TEST-LOCK", "name": "Locking"}
      """
    And I save the response field "$.id" as "id"
    And I send a PUT request to "/api/activities/{id}" with body:
      """
      {"code": "TEST-LOCK", "name": "First change", "version": 0}
      """
    And I send a PUT request to "/api/activities/{id}" with body:
      """
      {"code": "TEST-LOCK", "name": "Second change from an old copy", "version": 0}
      """
    Then the response status is 409
    And the response field "$.code" is "CONCURRENT_MODIFICATION"

  Scenario: Codes are unique in each catalog
    Given I am logged in as "admin@gep.example"
    When I send a POST request to "/api/departments" with body:
      """
      {"code": "dev", "name": "Another development"}
      """
    Then the response status is 409
    And the response field "$.code" is "CODE_DUPLICATED"

  Scenario: A sector that has clients cannot be deleted
    Given I am logged in as "admin@gep.example"
    When I send a GET request to "/api/sectors"
    And I save the response field "$[?(@.code == 'BANKING')].id" as "bankingId"
    And I send a DELETE request to "/api/sectors/{bankingId}"
    Then the response status is 409
    And the response field "$.code" is "RESOURCE_IN_USE"
