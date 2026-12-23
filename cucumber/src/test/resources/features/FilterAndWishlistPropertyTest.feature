Feature: Dubizzle Property Filter and Wishlist

  Scenario: Filter rental properties and add to favorites
    Given the user is on the Dubizzle homepage
    And the user logs in with the test account
    When the user navigates to the Properties section
    And the user selects "Rent" from the property type dropdown
    And the user clicks the Find button
    Then rental property listings should be displayed
    When the user clicks on the first property listing
    Then the property details should display rental information
    When the user adds the property to favorites
    Then the property should be marked as favorited
