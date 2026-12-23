Feature: Job Application on Dubizzle

  Scenario: User applies to a job using Quick Apply
    Given the user is on the Dubizzle homepage
    And the user logs in with the test account
    When the user navigates to the Jobs section
    Then job listings should be visible on the page
    When the user clicks on a Quick Apply button
    Then the job application form should be displayed
    When the user fills the application form with test data
    And the user submits the application
    Then the application should be successfully submitted
