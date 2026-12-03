@TS28 @TS29 @TS30 @TS31
Feature: TS28–TS31 · Chambita IA
  As a Developer, I want the assistant to suggest project drafts, analyze proposals and coach students
  through a replaceable language model gateway, without deciding for the user.

  Scenario: Project draft from a free description (TS28, US39)
    Given a client "Rosa" is registered and signed in
    When "Rosa" sends a POST request to "/api/v1/assistant/project-drafts" with:
      """
      {"description":"Tengo una tienda de ropa en Gamarra y quiero un catálogo para enviar por WhatsApp a mis clientes. Mi correo es rosa@gmail.com"}
      """
    Then the response status is 200
    And the response field "$.sufficient" is "true"
    And the response field "$.category" is "GRAPHIC_DESIGN"
    And the response field "$.aiGenerated" is "true"
    And the response list "$.deliverables" has 2 items

  Scenario: Only clients can ask for a project draft
    Given a verified student "Valeria" with the category "GRAPHIC_DESIGN"
    When "Valeria" sends a POST request to "/api/v1/assistant/project-drafts" with:
      """
      {"description":"Necesito un logo para mi emprendimiento de postres"}
      """
    Then the response status is 403

  Scenario: Analysis of each proposal with a rule-based fit score (TS29, US40)
    Given a client "Rosa" is registered and signed in
    And a verified student "Valeria" with the category "GRAPHIC_DESIGN"
    And "Rosa" published a project "Logo para mi tienda" with budget 300
    And "Valeria" sent a proposal for 250 in 5 days
    Then the proposal insights of the project are "COMPLETED"
    And the response field "$[0].fitScore" is "72"
    And the response field "$[0].breakdown.skills" is "35"
    And the response field "$[0].summary" is "Propone tres bocetos dentro del presupuesto."

  Scenario: The client still sees the fit score when the model does not answer (QA10)
    Given the language model does not answer
    And a client "Rosa" is registered and signed in
    And a verified student "Valeria" with the category "GRAPHIC_DESIGN"
    And "Rosa" published a project "Logo para mi tienda" with budget 300
    And "Valeria" sent a proposal for 250 in 5 days
    Then the proposal insights of the project are "PARTIAL"
    And the response field "$[0].fitScore" is "72"
    And the response field "$[0].aiGenerated" is "false"

  Scenario: Only the owner of the project sees the analyses
    Given a client "Rosa" is registered and signed in
    And a client "Pedro" is registered and signed in
    And a verified student "Valeria" with the category "GRAPHIC_DESIGN"
    And "Rosa" published a project "Logo para mi tienda" with budget 300
    When "Pedro" sends a GET request to "/api/v1/assistant/projects/{projectId}/proposal-insights?sort=fit"
    Then the response status is 403

  Scenario: Coach reviews a proposal before it is sent (TS30, US41)
    Given a client "Rosa" is registered and signed in
    And a verified student "Valeria" with the category "GRAPHIC_DESIGN"
    And "Rosa" published a project "Logo para mi tienda" with budget 300
    When "Valeria" sends a POST request to "/api/v1/assistant/proposal-reviews" with:
      """
      {"projectId":"{projectId}","price":400,"deliveryDays":5,"message":"Hola, puedo hacerlo"}
      """
    Then the response status is 200
    And the response field "$.priceAssessment" is "ABOVE_RANGE"
    And the response field "$.coversDeliverables" is "false"
    And the response list "$.suggestions" has 1 items

  Scenario: Recommendations when the proposal is not chosen (US42)
    Given a client "Rosa" is registered and signed in
    And a verified student "Valeria" with the category "GRAPHIC_DESIGN"
    And "Rosa" published a project "Logo para mi tienda" with budget 300
    And "Valeria" sent a proposal for 250 in 5 days
    When "Rosa" sends a POST request to "/api/v1/projects/{projectId}/proposals/{proposalId}/decline"
    Then the feedback of the proposal is available for "Valeria"
    And the response list "$.recommendations" has 1 items

  Scenario: The assistant is unavailable without breaking the main flow
    Given the language model does not answer
    And a client "Rosa" is registered and signed in
    When "Rosa" sends a POST request to "/api/v1/assistant/project-drafts" with:
      """
      {"description":"Quiero una página web para mi restaurante con la carta y reservas"}
      """
    Then the response status is 422
