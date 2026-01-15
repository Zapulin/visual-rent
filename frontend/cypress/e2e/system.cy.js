describe('Sistema E2E - VisualRent', () => {
  it('Carrega correctament la pàgina principal', () => {

    cy.visit('http://localhost:3000')

    cy.url().should('include', 'localhost:3000')

    cy.contains(/VisualRent/i)
  })
})
