Feature:  'Login' with google
@regression
Scenario: Capture Google login error message
  Given the user is on the ZigWheels home page
  When the user clicks on the login icon
  And selects login with Google
  Then the user enters invalid email "invalid_user_123@gmail.com" and captures the error