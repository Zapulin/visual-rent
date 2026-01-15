describe('E2E - Accés protegit', () => {
  it('Un usuari autenticat pot accedir a crear producte', () => {


    // Tancar sessió si està autenticat
    cy.visit('http://localhost:3000/login')
    cy.get('body').then($body => {
      if ($body.find('button:contains("Tancar sessió")').length) {
          cy.contains('button', 'Tancar sessió').click()
      }
    })

    // Autenticar l'usuari nou
    cy.visit('http://localhost:3000/login')

    cy.get('#username').type('juanpa@uoc.edu')
    cy.get('#password').type('12345')

    cy.get('button[type="submit"]').click()

    cy.visit('http://localhost:3000/new-product')

    cy.url().should('include', '/new-product')

    cy.get('form').should('exist')
  })
})
