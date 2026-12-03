@TS14
Feature: TS14 · API documentation
  As a Developer, I want the OpenAPI documentation to publish the real address of the API so I can try the endpoints from Swagger UI.

  Scenario: Server URL behind the HTTPS proxy of Vercel
    When an anonymous user sends a GET request to "/v3/api-docs" through the HTTPS proxy "chambita-web-services.vercel.app"
    Then the response status is 200
    And the response field "$.servers[0].url" is "https://chambita-web-services.vercel.app"
