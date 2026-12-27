
@ui02 @pim @regression
Feature: PIM Page Functions

  Background:  login to app and navigate to module
    Given User login to application with valid credentials
    And User open the "PIM" page


  @smoke
  Scenario: Authorized user should add a new employee
    And user click to add employee page
    When User enter employee information
    Then new employee should be added to list

  Scenario Outline: Authorized user should add multiple new employees
    And user click to add employee page
    When User enter employee informations as "<firstname>", "<middlename>", "<lastname>"
    Then new employee should be added to list

    Examples:
      | firstname | middlename | lastname    |
      | Stephon   |            | Howe        |
      | Fausto    | Van        | Rogahn      |
      | Margaret  | Vidal      | Waters      |

  Scenario: Authorized user should search an existing employee
    And user click to add employee page
    And User enter employee information
    And new employee should be added to list
    When User search the added employee by id
    Then the added employee should be listed in search results

  Scenario: Authorized user should delete an existing employee
    And user click to add employee page
    And User enter employee information
    And new employee should be added to list
    And User search the added employee by id
    When User delete the found employee
    Then the added employee should no longer be found
