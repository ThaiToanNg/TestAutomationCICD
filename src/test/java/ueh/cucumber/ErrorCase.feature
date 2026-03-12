@tag
Feature: Error case
  I want to verify error case
  Background:
    Given I navigate to Landing page

  @Negative
   Scenario Outline: : Loggin failed
    Given I logged in with user name and password <userName> and <password>
    Then system should display error message: "Incorrect email or password."
    Examples:
      | userName                  | password        |
      | thaitoanng2412@gmail.com  | Thaitoan@24     |