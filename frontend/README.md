# Git&Run Frontend

Arxius frontals de la botiga Git&Run.

## Desenvolpuament

Necessitaràs:

- [Node.js](https://nodejs.org/en/) versio v18
- [npm](https://www.npmjs.com/) versio 10

Pr primer cop, per instal·lar les dependències executa:

### `npm install`

Després, per iniciar el servidor de desenvolupament:

### `npm start`

Pots fer servir `axios` per a la comunicació amb el backend i `Tanstack Query` 
per a la gestió de l'estat de les dades (similar a `redux`).

S'ofereix un component global a `components/Toast.tsx` per a mostrar
notificacions a l'usuari.

## Testeig

Per a executar els tests unitaris i d'integració del frontend cal executar:

### `npm test`

S'ha emprat [Jest](https://jestjs.io/) per a desenvolupar i executar els tests. I la llibreria `testing-library` 
per a comprovar els components React. D'altra banda, com a recurs per simular les crides a l'API, s'ha seguit 
la guia de [Tanstack Query Testing](https://tanstack.com/query/v4/docs/framework/react/guides/testing#our-first-test).

# Git&Run Backend

## Testeig

Per executar els tests del microservei productcatalog cal situar-se al directori `backend/productcatalog-service` i executar:
### `mvn test`
Això executa tots els tests definits a la carpeta `src/test/java`.

### Tests unitaris
Els tests unitaris es troben al fitxer `src/test/java/edu/uoc/epcsd/productcatalog/ProductCatalogApplicationTests.java`.
Aquests tests verifiquen el correcte funcionament de les diferents funcionalitats del servei de catàleg de productes.
#### Tests inclosos:
- `contextLoads()`: Comprova que el context de l'aplicació es carrega correctament.
- `createProduct_Ok()`: Verifica que es pot crear un producte amb dades vàlides.
- `createProductNoData_ShouldReturnBadRequest()`: Comprova que es retorna un `Error 400: Bad request` quan s'intenta crear un producte sense dades.
- `createProductInvalidPrice_ShouldReturnBadRequest()`: Verifica que es retorna un `Error 400: Bad request` quan s'intenta crear un producte amb un preu invàlid (per exemple, un preu amb valor negatiu).
- `getAllProducts_ShouldReturnListOfProducts()`: Comprova que es pot obtenir la llista de tots els productes existents.

### Tests d'integració
Els tests d'integració del repositori del catàleg de productes es troben al fitxer `src/test/java/edu/uoc/epcsd/productcatalog/Integration/ProductCatalogRepositoryIntegrationTests.java`.
Aquests tests utilitzen @DataJpaTest i una base de dades configurada per a test per verificar la integració entre el repositori JPA i el model de domini.

#### Funcionament:
- En el `setUp()` es crea una categoria i dos productes d'exemple, que es persisteixen mitjançant TestEntityManager.

#### Test inclòs:
- `findAllProducts()`: Comprova que productRepository.findAllProducts() retorna tots els productes existents, incloent-hi els afegits durant la preparació del test.

Els tests d'integració del controlador del catàleg de productes es troben al fitxer `src/test/java/edu/uoc/epcsd/productcatalog/Integration/ProductCatalogRESTControllerIntegrationTests.java`.
#### Aquests tests utilitzen:
- `@SpringBootTest(webEnvironment = RANDOM_PORT)`: Arrenca el servidor real en un port aleatori.
- `TestRestTemplate`: Envia crides HTTP reals a l’aplicació.

#### Funcionament:
- En el `setup()` es crea una categoria via `API (POST /categories)` i dos productes nous via `API (POST /products)`.

Aquests productes s’utilitzen com a referència per comprovar els resultats del controlador REST.

#### Test inclòs:
- `testGetAllProducts()`: Verifica que `GET /products` retorna la llista de productes esperada, amb totes les seves propietats.

## Desplegament

WIP
