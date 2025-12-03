Feature: C1 - Client Account Management

  As a client, I want to manage my personal account information and login credentials
  so that I can securely access and maintain my user profile.

  # US-C1.1: Create Account
  Scenario: Create a new client account with all required fields
    Given a client with name "Alice" and email "alice@example.com" and password "secret"
    When the client creates an account
    Then the account is created with a unique customer id
    And the account can be retrieved by email "alice@example.com"

 # US-C1.2: Login
  Scenario: Successful login with correct credentials
    Given an existing client account with email "login@example.com" and password "pwd123"
    When the client logs in with email "login@example.com" and password "pwd123"
    Then the login should be successful

  # US-C1.3: Read Account Information
  Scenario: View account information of an authenticated client
    Given an existing client account with email "view@example.com" and password "pwd123"
    When the client logs in with email "view@example.com" and password "pwd123"
    Then the account can be retrieved by email "view@example.com"

  # US-C1.4: Update Account Information
  Scenario: Successfully update account information with valid data
    Given an existing client account with email "update@example.com" and password "pwd123" for update
    When the client updates the name to "Updated Name" and email to "updated@example.com" and password to "newpwd"
    Then the updated account has email "updated@example.com"


  # US-C1.5: Delete Account
  Scenario: Delete an account after user confirmation
    Given an existing client account with email "delete@example.com" and password "pwd123" for deletion
    When the client confirms account deletion
    Then the account should no longer be retrievable

  #Scenario: Do not delete an account if the user does not confirm
   # Given an existing client account with email "nodelete@example.com" and password "pwd123" for deletion
   # When the client does not confirm account deletion
   # Then the account can be retrieved by email "nodelete@example.com"

   #Scenario: Fail to create an account when required fields are missing
   # Given a client with name "" and email "invalid@example.com" and password "secret"
   # When the client creates an account
   # Then the registration should fail

 # Scenario: Failed login with wrong password
  #  Given an existing client account with email "login2@example.com" and password "pwd123"
   # When the client logs in with email "login2@example.com" and password "wrong"
   # Then the login should fail

    #Scenario: Fail to update account information when required fields are invalid
   # Given an existing client account with email "update2@example.com" and password "pwd123" for update
   # When the client updates the name to "" and email to "newmail@example.com" and password to "newpwd"
   # Then the registration should fail
