
@ui01 @login @regression
Feature: Login To Page

  @smoke
  Scenario: Users with valid credentials should login to application
    Given navigate to login page
    When the user enter valid "username" and "password"
    Then user should login to application


  Scenario Outline: Users with invalid credentials should not login to app
    Given navigate to login page
    When the user enter invalid "<username>" and "<password>"

    Then the user should not login to app
    Examples:
      | username | password |
      | Admin    | Admin    |
      | admin    | admin12  |
      | admin    | admin    |
      | test     | test     |

  Scenario: Users should see required messages when fields are empty
    Given navigate to login page
    When the user submits the login form without credentials
    Then required messages should be displayed for username and password

  Scenario: Logged in user should be able to logout
    Given navigate to login page
    When the user enter valid "username" and "password"
    And user should login to application
    And the user logs out
    Then the user should be redirected to login page
