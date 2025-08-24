# Point-of-Sale (POS) Project

This repository contains a demo **Point-of-Sale (POS)** system implemented as part of a take-home exercise. It demonstrates 
checkout flow, idempotency, cart management, peripherals, and extensibility. 

> This project is not production-ready - it uses in-memory state and mock gateways

## Features

- **Cart & Checkout**: add/remove products, adjust quantities, checkout with cashier
- **Idempotency checkout**: `X-Idempotency-Key` prevents duplicate orders on retries
- **Mock payment gateways**: `CASH`, `CARD`, `MOBILE` with availability flags via env vars
- **Payment availability**: frontend periodically pulls availability of each payment 
- **Peripherals**: support for keyboard input, WebSerial barcode scanners, and camera scanning 
- **Frontend**: React + Vite. Spinner and "Processing..." feedback on checkout
- **Backend**: SpringBoot + REST API
- **Tests**: Unit & integration coverage (cart, services, controllers, payments, exception handling)
- **Deployment**: Runs locally or with [Docker](docker-compose.yml)

#### UI/UX

Cashier/customer views all available products and their prices. The right-side menu shows current cart, as well as a list
of available payment methods

![ui_cart](/docs/img/ui_cart.png)

Upon successful payment a modal window with receipt is displayed

![ui_card_success](/docs/img/ui_card_success.png)

Cashier/customer is able to print receipt with auto-generated QR code 

![ui_print_receipt](/docs/img/ui_print_receipt.png)

## Architecture

- Backend (SpringBoot)
  - REST controllers for products, carts, checkout, payments
  - `CartService` keeps per-terminal carts (in-memory)
  - `PaymentRegistry` wires in gateways
  - `CheckoutController` enforces idempotency & validates payments
  - Exception handling unified via `ApiExceptionHandler` -> RFC 7807 `ProblemDetail`
- Frontend (React)
  - Cart UI, product grid, scanner components
  - Checkout communicates with backend via REST + idempotency key
  - UX feedback: disabled buttons, spinner, error alerts

#### Architecture Overview:

![architecture-overview](/docs/diagrams/architecture-overview.png)

#### Checkout Sequence:

![checkout-sequence](/docs/diagrams/checkout-sequence.png)

### Idempotency

All `POST /api/checkout` calls must include `X-Idempotency-Key` header
- if the same key is retried, the backend returns the same order
- prevents double charges on network hiccups or cashier double-click
- currently stored in-memory; in production this would live in Redis with TTL

### Extensibility

- Payment providers are abstracted behind a `PaymentGateway` interface
- Products and inventory are stored in repositories; replacing in-memory store with a database requires only swapping repository implementation
- Scanners are abstracted at the frontend (keyboard, serial, camera). More devices can be added by extending hooks or components
- Backend already exposes REST APIs, so multiple POS terminals can call it

### Limitations

- In-memory carts & products (no DB)
- Single-node only (no shared state between multiple POS terminals)
- Payments simulated only (no real integrations)
- No external accounting integration (but hooks exist for extension)
- Barcode scanner peripherals are not tested 

## Running the Project

The easiest way is to use Docker. No need to install Java or Node locally.

```bash
# clone repo
git clone https://github.com/matanai/pos-project
cd pos-project

# run (use the right command for your Docker version)
docker-compose up --build     # old Docker versions
# or 
docker compose up --build     # new Docker versions
```

Application exposes following endpoints:
- **Frontend (UI)**: http://localhost:5173
- **Backend API**: http://localhost:8080/api
- **Swagger API Docs**: http://localhost:8080/swagger-ui.html

You can simulate payment outages by uncommenting env vars in [docker-compose.yml](docker-compose.yml):

```yml
  environment:
#    CASH_DOWN: "true"
#    MOBILE_DOWN: "true"
    CARD_DOWN: "true"
```

## Note for Apple Silicon (M1/M2) Users 

On macOS with M1/M2 chips, Docker Desktop can be heavy. [Colima](https://github.com/abiosoft/colima) is a lightweight alternative for running containers locally. 
If you use Colima, you can start a VM optimized for this project like so: 

```bash
# Start Colima with a VM profile called "pos"
colima start -p pos \
  --arch aarch64 \          # architecture: Apple Silicon
  --vm-type vz \            # use Apple Virtualization Framework (faster on macOS 13+)
  --vz-rosetta \            # enable Rosetta for x86/amd64 images if needed
  --cpu 4 \                 # allocate 4 vCPUs
  --memory 6                # allocate 6GB RAM
```

Then point Docker to use this context: 

```bash
docker context use colima-pos
```

And check it's running:

```bash
colima status -p pos
```

Now you can run the usual:

```bash
docker-compose up --build
```

## Local Development

If you want to run frontend and backend directly on your machine:

### Backend (SpringBoot)

**Requirements**: **Java 21** and **Maven 3.9+**

```bash
cd backend
./mvnw spring-boot:run
```

Runs on http://localhost:8080

### Frontend (React + Vite)

**Requirements**: **Node 18+** and **npm**

```bash
cd frontend
cp .env.local.example .env.local   # configure backend URL if needed
npm install
npm run dev
```

Runs on http://localhost:5173

> By default, the frontend expects the backend at http://localhost:8080/api. You can override this by editing `.env.local`

## Testing

Run backend test:

```bash
cd backend
./mvnw test
```