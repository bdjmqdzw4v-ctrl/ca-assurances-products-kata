# Product API

REST API for product management and shopping cart invoice calculation, built with Spring Boot 3.

---

## Prerequisites

| Tool | Minimum version |
|------|----------------|
| Java | 17 |
| Maven | 3.9+ (or use the included `./mvnw` wrapper) |
| Postman | Any recent version |

No database setup required — the product catalog is served by a built-in mock endpoint.

---

## Setup

Clone the repository and move into the project folder:

```bash
git clone <repository-url>
cd productapp
```

Install dependencies (downloads on first run):

```bash
./mvnw dependency:resolve
```

---

## Running the application

```bash
./mvnw spring-boot:run
```

The server starts on **port 8080**. You should see this line in the logs:

```
Tomcat started on port 8080 (http)
```

To stop it, press `Ctrl + C`.

---

## Testing with Swagger UI

Once the app is running, open your browser:

```
http://localhost:8080/swagger-ui/index.html
```

You will see two groups of endpoints:

### Produits
- `GET /api/products` — returns the full catalog with calculated TTC price for each product
- `GET /api/products/{id}` — returns a single product by ID

### Panier
- `POST /api/basket` — submit a cart and receive a detailed invoice

#### Try it out — Swagger walkthrough

1. Click on an endpoint
2. Click **Try it out**
3. Fill in the parameters or request body
4. Click **Execute**
5. Read the response in the **Responses** section below

Example request body for `POST /api/basket`:

```json
{
  "items": [
    { "productId": 6, "quantity": 2 },
    { "productId": 9, "quantity": 1 }
  ]
}
```

---

## Testing with Postman

### Import the collection

1. Open Postman
2. Click **File → Import**
3. Select the file `Product-API.postman_collection.json` at the root of the project
4. The collection **Product API** will appear in your left panel

### Collection structure

```
Product API
├── Produits
│   ├── GET tous les produits
│   ├── GET produit par ID (trouvé)
│   ├── GET produit par ID (FOOD importé)
│   ├── GET produit par ID (BOOK)
│   └── GET produit par ID (introuvable)
└── Panier
    ├── POST panier — valide (mixte)
    ├── POST panier — FOOD non-importé (taxe zéro)
    ├── POST panier — produit importé OTHER (TVA 20% + import 5%)
    ├── POST panier — MEDICINE importé (import 5% uniquement)
    ├── POST panier — panier vide (400)
    └── POST panier — produit inconnu (404)
```

### Run a single request

Select any request and click **Send**. The expected response is described in the request description.

### Run the full collection

To execute all requests at once and see which pass:

1. Click the **...** menu next to **Product API** in the left panel
2. Select **Run collection**
3. Click **Run Product API**

Each request has automated **Tests** that validate the response — green = pass, red = fail.

### Base URL

The collection uses a variable `{{baseUrl}}` set to `http://localhost:8080`. If you change the port, update it via:

**Collection → Variables tab → `baseUrl`**

---

## Available product IDs

| ID | Label | Type | Imported | Price HT | Price TTC |
|----|-------|------|----------|----------|-----------|
| 1 | Pain complet | FOOD | No | 2.40 | 2.40 |
| 2 | Skyr | FOOD | No | 2.50 | 2.50 |
| 3 | Chocolat noir 70% | FOOD | Yes | 3.50 | 3.70 |
| 4 | Doliprane 500mg | MEDICINE | No | 2.50 | 2.50 |
| 5 | Ibuprofène 400mg | MEDICINE | Yes | 4.00 | 4.20 |
| 6 | Les fourmis | BOOK | No | 9.00 | 9.90 |
| 7 | Harry Potter | BOOK | Yes | 12.50 | 14.40 |
| 8 | Casque audio Bluetooth | OTHER | No | 39.99 | 47.99 |
| 9 | Parfum Chanel No5 | OTHER | Yes | 100.00 | 125.00 |
| 10 | Montre connectée | OTHER | Yes | 119.99 | 149.99 |
| 11 | Cahier A4 | OTHER | No | 2.99 | 3.59 |
| 12 | Aspirine 500mg | MEDICINE | No | 1.80 | 1.80 |

---

## Tax rules

| Product type | VAT |
|---|---|
| FOOD | 0% |
| MEDICINE | 0% |
| BOOK | 10% |
| OTHER | 20% |

An additional **5% import tax** applies to all imported products, regardless of type.

Each tax amount is **rounded up to the nearest 5 cents** before being added to the price.

Formula: `TTC = HT + round(HT × VAT / 100) + round(HT × importTax / 100)`

---

## Running the tests

```bash
./mvnw test
```

Expected output:

```
Tests run: 46, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Test breakdown:

| Suite | Tests | Scope |
|---|---|---|
| `TaxServiceTest` | 20 | Unit — rounding rules, all tax combinations |
| `BasketServiceTest` | 7 | Unit — invoice calculation, error cases |
| `ProductServiceTest` | 5 | Unit — catalog enrichment, 404 handling |
| `BasketControllerIT` | 7 | Integration — full HTTP stack |
| `ProductControllerIT` | 6 | Integration — full HTTP stack |
| `ProductappApplicationTests` | 1 | Context loads |
