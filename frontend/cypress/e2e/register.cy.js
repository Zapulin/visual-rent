describe('E2E - Registre', () => {
  it('Registre d’un nou usuari', () => {

    cy.intercept('GET', '**/user-service/auth/me', {
      statusCode: 401
    })

    cy.visit('http://localhost:3000/signup')

    const email = `test${Date.now()}@gmail.com`

    cy.get('#email').type(email)
    cy.get('#fullName').type('Usuari Cypress')
    cy.get('#phoneNumber').type('600123123')
    cy.get('#password').type('12345')

    cy.get('button[type="submit"]').click()


    cy.url().should('include', '/login')
    cy.contains(/iniciar sessió|login/i)
  })
})

