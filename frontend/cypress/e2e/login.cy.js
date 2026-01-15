describe('E2E - Login', () => {
  it('Login d’un usuari existent', () => {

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

    cy.url().should('not.include', '/login')
    cy.contains('Tancar sessió')
  })
})
