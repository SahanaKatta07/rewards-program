# Rewards Program System  

This is a **Spring Boot project** that simulates a rewards/loyalty program for customers.  
Customers earn reward points based on their transactions, and the system exposes REST APIs to retrieve customer and reward details.  

---

## Design Notes  

- **Layered architecture**: clean separation of concerns → **Controller → Service → Repository**.  
- **CSV-backed persistence**: customers and transactions are read from `customers.csv` and `transactions.csv`. This simulates a simple in-memory database and can be replaced with a real DB later.  
- **Validation & error handling**: request params validated, custom `NotFoundException` mapped to proper HTTP status codes.  
- **Java 8 Streams**: used for reward calculations, grouping, and summaries.  
- **Async endpoint**: demonstrates non-blocking behavior using `@Async` and `CompletableFuture`.  

---

## API Endpoints  

Base path: `/api/rewards`  

### 1. Rewards APIs  
- `GET /api/rewards/{customerId}?months=3&end=2025-08-29`  
  → Rewards for a given customer over the last N months (default = 3).  

- `GET /api/rewards/{customerId}/async?months=3&end=2025-08-29`  
  → Same as above, but response is simulated async fetch.  

- `GET /api/rewards/summary?months=3&end=2025-08-29`  
  → Rewards summary for all customers over the last N months.  

- `GET /api/rewards/health`  
  → Health check endpoint.  

---

### 2. Customer APIs  
- `GET /api/rewards/customers`  
  → Fetch all customers.  

- `GET /api/rewards/customers/search?phone={phone}`  
  → Search for a customer by phone number.  

- `GET /api/rewards/customers/{id}/rewards`  
  → Rewards for a given customer (shortcut endpoint without query params).  

---

## Reward Calculation Logic  

- For every transaction above **₹100**:  
  - **2 points** for each ₹1 spent over 100.  
- For amounts between **₹50 and ₹100**:  
  - **1 point** per ₹1.  
- Example: a ₹120 purchase = **90 points**.  

---




