describe('E2E - Flux Crear Producte', () => {
  it('Un usuari autenticat pot crear un producte', () => {


    cy.intercept('GET', '**/user-service/auth/me', {
      statusCode: 200,
      body: { username: 'juanpa@uoc.edu' }
    })

    cy.intercept('POST', '**/auth/login', {
      statusCode: 200,
      body: { token: 'fake-jwt-token' }
    })


    cy.intercept('GET', '**/product-service/categories/**', {
      statusCode: 200,
      body: [
        { id: 1, name: 'Càmeres' },
        { id: 2, name: 'Accessoris' }
      ]
    })


    cy.intercept('POST', '**/product-service/products/**', {
      statusCode: 201,
      body: { id: 1 }
    })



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

    const random = Date.now()

    cy.get('input[placeholder="Nom del producte"]').type(`Càmera Test canon`)
    cy.get('textarea[placeholder="Descripció del producte"]').type('Producte de prova creat amb Cypress')
    cy.get('input[placeholder="Marca del producte"]').type('Canon')
    cy.get('input[placeholder="Model del producte"]').type('EOS 90D')

    cy.get('[data-testid="categoria-select"]').select('Càmeres')

    cy.get('input[type="number"]').type('10')

    cy.get('button[type="submit"]').click()

    cy.url().should('not.include', '/new-product')
  })
})
