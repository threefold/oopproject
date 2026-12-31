# Pre-Loved Marketplace (OOP Project)

A Java Swing desktop application for a second-hand ("pre-loved") marketplace,
run by a shop company that owns and manages the inventory (seller/staff
accounts) while customers browse and buy (buyer accounts). Built to
demonstrate OOP concepts: inheritance, polymorphism, interfaces,
encapsulation, custom exceptions and the MVC pattern (model / view /
controller).

## Roles

- **Seller (shop staff)** — sees the "My Listings" tab only: add, update and
  soft-delete and restore the shop's items. Sellers cannot buy.
- **Buyer (customer)** — sees the "Marketplace" tab only: search items and
  buy them with reward-point redemption. Buyers cannot create listings.

## Features

- **Login & registration** — buyer and seller roles (each sees only its own tab), soft-deleted accounts cannot log in
- **Marketplace tab** — search items by keyword + category, buy with reward-point redemption
- **My Listings tab** — add / update / soft-delete / restore your own items (double-click a row to edit)
- **Checkout** — live price preview while typing, points = discount (1 point = RM0.10),
  payment is taken from the buyer's money balance
- **Balance** — buyer's money balance (RM) shown in checkout and profile; top up with
  any amount more than RM1.00 (no upper limit)
- **Rewards** — points earned per item category (polymorphic `calculateRewardPoints()`),
  full points history in `reward_logs`
- **Profile** — update name/email/password, deactivate account (soft delete), top up points and balance(only for buyers)
- **PDF receipt** — exported per purchase via OpenPDF (`receipt_<tx_id>.pdf`)
- **Sales report** - salesreport_<seller_id>.pdf with header, ITEMS SOLD table, SALES SUMMARY
- **History tab** - role-dependent (buyer = points+purchase history; seller = My Sales + export PDF + deleted listings + restore)

## Requirements

- JDK 17 or newer (compiled with `--release 17`, so any Java 17+ runs it)
- XAMPP (MySQL) running on `localhost:3306`
- Jars in `lib/`: `mysql-connector-j-8.4.0.jar`, `openpdf-1.3.43.jar`

## Setup

1. Start MySQL in XAMPP.
2. In phpMyAdmin, open the **SQL** tab and paste the whole of
   `database/myoop.sql`, then press **Go**.
3. Double-click `run.bat` — it compiles the project and starts the app.
   No Eclipse needed.

If your MySQL credentials differ, edit `DatabaseConnection.java`.

`run.bat` always recompiles with `--release 17` before running, so the
"UnsupportedClassVersionError / class file version 71.0" error (older Java
runtime + newer compiled classes) cannot happen.

## Demo accounts (password `1234`)

| Name         | Email             | Role   | Points | Balance (RM) |
|--------------|-------------------|--------|--------|--------------|
| David Goh    | david@test.com    | seller | 0      | 0.00         |
| Alice Tan    | alice@test.com    | seller | 150    | 0.00         |
| Bob Lim      | bob@test.com      | buyer  | 80     | 500.00       |
| Charlie Wong | charlie@test.com  | buyer  | 40     | 100.00       |

## Reward rules

- Redeem: 1 point = RM0.10 off, discount capped at the item price; only the
  points actually used are deducted.
- Payment: the final price is deducted from the buyer's money balance
  (top up first if the balance is not enough — any amount more than RM1.00).
- Earn (per category, plus condition bonus "New" +15 / "Like New" +10):
  - Electronics: 2 points per RM1
  - Clothing: 1 point per RM1 + flat 5
  - Books: 1 point per RM1 + flat 20
