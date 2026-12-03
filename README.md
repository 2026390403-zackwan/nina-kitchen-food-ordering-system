# Food Ordering & Menu Management

Java EE (Jakarta EE 10) web app using **servlets + JSP/JSTL + plain JDBC**, no framework. Runs on Tomcat 10.1 (embedded via Heroku `webapp-runner`) with Heroku Postgres.

## MVC layout

| Layer | Package / folder | Role |
|---|---|---|
| Model | `com.foodorder.model` | POJOs mirroring the 3NF tables (User, Address, Category, Product, Order, OrderItem, Payment) + session `CartItem` |
| DAO | `com.foodorder.dao` | All SQL (PreparedStatements). `OrderDAO.placeOrder` is one transaction (row lock, stock check/decrement, price snapshot, payment row) |
| Controller | `com.foodorder.controller` | Servlets; each reads input, calls DAOs, forwards to a view |
| View | `WEB-INF/views` | JSPs (not directly reachable); shared `fragments/header.jspf` + `footer.jspf` |
| Cross-cutting | `filter/AuthFilter`, `util/*` | Login/role checks, DB connection, PBKDF2 password hashing, schema bootstrap |

Table `ORDER` is named `orders` and `USER` is `users` in SQL because both are reserved words in PostgreSQL. Everything else follows your column names.

## Features
- **Customer:** register/login, browse menu by category, cart, manage addresses, checkout (address + payment method), order history, cancel pending orders (stock restored).
- **Admin:** CRUD for categories and products (price, stock, availability), view all orders, update order and payment status.

## Run locally
1. Create a local database: `createdb foodorder` (defaults: `postgres`/`postgres` on localhost, override with `-Ddb.user -Ddb.password`) or export `DATABASE_URL=postgres://user:pass@host:5432/db`.
2. `mvn clean package`
3. `java -jar target/dependency/webapp-runner.jar --port 8080 target/food-ordering.war`
4. Tables are created automatically at startup from `src/main/resources/schema.sql`.

To get an admin account, set `ADMIN_EMAIL` and `ADMIN_PASSWORD` (min 8 chars) before starting; it is created on first boot if missing.

## Deploy to Heroku
```bash
git init && git add . && git commit -m "Initial commit"
heroku create
heroku addons:create heroku-postgresql:essential-0   # sets DATABASE_URL
heroku config:set ADMIN_EMAIL=you@example.com ADMIN_PASSWORD='a-strong-password'
git push heroku main
```
Heroku detects Maven, builds the WAR, and runs the `Procfile` (`webapp-runner` on `$PORT`). `system.properties` pins Java 17.

## Notes / next steps
- Payment is recorded (method + status) but there is no real gateway; admins mark payments PAID.
- Add CSRF tokens before production use.
- Heroku Postgres requires SSL; `DBUtil` already adds `sslmode=require` when `DATABASE_URL` is present.
