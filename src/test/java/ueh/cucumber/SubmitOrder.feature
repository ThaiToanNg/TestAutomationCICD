@tag
  Feature: Purchase order
    I want to purchase order
  Background:
    Given I navigate to Landing page

    @Regression
    Scenario Outline: Submit order for multiple products successfully
      Given I logged in with user name and password <userName> and <password>
      When I add products <productList> to cart
      And I click on cart button to initialize checkout
      And I checkout and submit the order with <userName>
      Then system should navigate me to Confirmation page with the productList I ordered
      Examples:
      | userName                  | password          | productList |
      | thaitoanng2412@gmail.com  | Thaitoan@2412     | Zara,iphone |