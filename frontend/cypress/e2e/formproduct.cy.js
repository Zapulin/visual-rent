describe('E2E - Validació formulari Crear Producte', () => {
  it('No permet crear un producte si falten camps obligatoris', () => {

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

    cy.get('input[placeholder="Nom del producte"]').type('Producte incomplet')

    cy.get('button[type="submit"]').click()

    cy.url().should('include', '/new-product')

    cy.get(':invalid').should('exist')
  })
})
