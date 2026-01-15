describe('E2E - Estat autenticat', () => {
  it('Un usuari autenticat no veu l’opció d’iniciar sessió', () => {

    cy.intercept('GET', '**/user-service/auth/me', {
      statusCode: 401
    })

    cy.intercept('POST', '**/auth/login', {
      statusCode: 200,
      body: {
        token: 'fake-jwt-token'
      }
    })

    cy.visit('http://localhost:3000/login')

    cy.get('#username').type('juanpa@uoc.edu')
    cy.get('#password').type('12345')
    cy.get('button[type="submit"]').click()

    cy.contains('Tancar sessió')

    cy.contains('Iniciar sessió').should('not.exist')
  })
})
