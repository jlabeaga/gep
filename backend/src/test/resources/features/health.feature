Feature: Application health
  Operations teams and the container orchestrator need to know whether the backend is ready.

  Scenario: The health endpoint reports the application is up
    When I send a GET request to "/actuator/health"
    Then the response status is 200
    And the response field "$.status" is "UP"
