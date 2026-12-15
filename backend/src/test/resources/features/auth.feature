Feature: Authentication
  Users log in with their email and password and receive a JWT access token.
  Every API call except login requires that token.

  Scenario: A user logs in with valid credentials
    When I log in as "manager@gep.example" with password "password"
    Then the response status is 200
    And the response field "$.user.email" is "manager@gep.example"
    And the response field "$.user.role" is "MANAGER"

  Scenario Outline: Login fails with wrong credentials without revealing which part is wrong
    When I log in as "<email>" with password "<password>"
    Then the response status is 401
    And the response field "$.code" is "INVALID_CREDENTIALS"

    Examples:
      | email                | password      |
      | admin@gep.example    | wrong-pass    |
      | nobody@gep.example   | password      |

  Scenario: The API rejects requests without a token
    Given I am not logged in
    When I send a GET request to "/api/auth/me"
    Then the response status is 401
    And the response field "$.code" is "UNAUTHENTICATED"

  Scenario: A logged in user gets their own profile
    Given I am logged in as "employee@gep.example"
    When I send a GET request to "/api/auth/me"
    Then the response status is 200
    And the response field "$.displayName" is "Marta López"
    And the response field "$.role" is "EMPLOYEE"

  Scenario: A weak new password is rejected
    Given I am logged in as "employee@gep.example"
    When I change my password from "password" to "123"
    Then the response status is 400
    And the response field "$.code" is "VALIDATION_FAILED"

  Scenario: The current password must be correct to change it
    Given I am logged in as "employee@gep.example"
    When I change my password from "not-my-password" to "newPassw0rd"
    Then the response status is 422
    And the response field "$.code" is "CURRENT_PASSWORD_INVALID"

  @changesPasswords
  Scenario: A user changes their password and logs in with the new one
    Given I am logged in as "employee@gep.example"
    When I change my password from "password" to "newPassw0rd"
    Then the response status is 204
    When I log in as "employee@gep.example" with password "newPassw0rd"
    Then the response status is 200
