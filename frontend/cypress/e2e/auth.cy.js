describe('E2E - Flux de registre', () => {
  it('Des de login es pot accedir al registre', () => {

    cy.intercept('GET', '**/user-service/auth/me', {
      statusCode: 401
    })

    cy.visit('http://localhost:3000/login')

    cy.url().should('include', '/login')

    cy.contains("Registra't ara").click()

    cy.url().should('include', '/signup')
    cy.get('form').should('exist')
  })
})
