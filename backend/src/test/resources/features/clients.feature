@catalogData
Feature: Clients
  Client companies hire projects. Each one belongs to a business sector and is identified
  by its Spanish tax id (CIF), which is validated with its control character.

  Scenario: Clients are listed with the name of their sector
    Given I am logged in as "manager@gep.example"
    When I send a GET request to "/api/clients"
    Then the response status is 200
    And the response field "$[?(@.taxId == 'A58102344')].sectorName" is "Banking"

  Scenario: An administrator registers a client
    Given I am logged in as "admin@gep.example"
    When I send a GET request to "/api/sectors"
    And I save the response field "$[?(@.code == 'HEALTH')].id" as "healthId"
    And I send a POST request to "/api/clients" with body:
      """
      {"name": "Test Clinic S.L.", "taxId": "b-17483959", "sectorId": {healthId}}
      """
    Then the response status is 201
    And the response field "$.taxId" is "B17483959"
    And the response field "$.sectorName" is "Healthcare"

  Scenario Outline: Invalid or repeated tax ids are rejected
    Given I am logged in as "admin@gep.example"
    When I send a GET request to "/api/sectors"
    And I save the response field "$[0].id" as "sectorId"
    And I send a POST request to "/api/clients" with body:
      """
      {"name": "Test Company", "taxId": "<taxId>", "sectorId": {sectorId}}
      """
    Then the response status is <status>
    And the response field "$.code" is "<code>"

    Examples:
      | taxId     | status | code                     |
      | B17483958 | 400    | INVALID_ARGUMENT         |
      | A58102344 | 409    | CLIENT_TAX_ID_DUPLICATED |
