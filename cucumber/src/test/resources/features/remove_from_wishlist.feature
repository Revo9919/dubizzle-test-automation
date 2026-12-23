Feature: Dubizzle Remove Property From Wishlist

  Scenario: Remove a property from the wishlist/favorites
    Given the user is on the Dubizzle homepage
    And the user logs in with the test account
    When the user navigates to the Favourites page
    Then the wishlist should contain saved properties
    When the user removes the first property from the wishlist
    Then the property should be removed from favorites
