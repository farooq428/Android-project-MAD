# FoodLine backend

REST API for the Kotlin/XML food marketplace. It uses Express, MongoDB/Mongoose, bcrypt password hashes, JWT bearer tokens, and role/ownership checks. Customers can order food, sellers need admin approval before listing or managing food, and admin accounts can only be provisioned from the command line.

## Run locally

Requirements: Node.js 20+ and MongoDB (local or Atlas).

1. Copy `.env.example` to `.env`; set `MONGODB_URI` and a private random `JWT_SECRET` of at least 32 characters.
2. From this directory run `npm install`.
3. Create the first admin by setting `ADMIN_NAME`, `ADMIN_EMAIL`, and `ADMIN_PASSWORD` (at least 12 characters) in `.env`, then run `npm run admin:create`.
4. Run `npm run dev`. The API listens on port 3000 by default. `GET /api/health` reports API/database readiness.

For Android Emulator use `http://10.0.2.2:3000`; a physical phone must use the development computer's LAN IP and be on the same network. Use HTTPS for deployed environments. The existing Android app is currently a local in-memory prototype and must be wired to these endpoints separately.

## API conventions

Successful responses have `success: true` and a `data` object. Errors have `success: false` and a readable `message`. Protected calls send `Authorization: Bearer <token>`. Public registration accepts only `customer` or `seller`; seller registration also requires `shopName` and starts in `pending` state. Prices and totals are whole-number rupees. Product/order item names and prices are snapshotted when an order is placed, and the server calculates the total from current products rather than trusting a client total.

### Authentication

| Method | Path | Access | Body / purpose |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | `{name,email,phone,password,role,shopName?}` |
| POST | `/api/auth/login` | Public | `{email,password}` |
| GET | `/api/auth/me` | Any signed-in user | Current user profile |

Responses from register/login include `{data:{user,token}}`. Passwords must be at least 8 characters. Admin is never a public registration role.

### Menu and seller products

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/api/products?q=&category=&page=1&limit=20` | Public | Search approved sellers' active menu items |
| GET | `/api/products/mine` | Seller | List own products, including inactive items |
| POST | `/api/products` | Approved seller | Create `{name,description,price,category}` |
| PATCH | `/api/products/:id` | Approved owner | Replace editable product fields |
| DELETE | `/api/products/:id` | Approved owner | Deactivate product (soft delete) |
| GET | `/api/sellers` | Public | List approved seller shops |

Food objects expose `id`, `name`, `description`, `price`, `category`, `sellerId`, and `sellerName`, matching the Android food-card needs.

### Orders

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| POST | `/api/orders` | Customer | Place `{customerName,customerPhone,deliveryAddress,items:[{productId,quantity}]}` |
| GET | `/api/orders/mine` | Customer | List only the caller's orders |
| GET | `/api/orders/seller` | Approved seller | List only orders/items for that seller |
| PATCH | `/api/orders/:id/status` | Approved seller | Advance that seller's part with `{status:"Accepted"}`, then `Preparing`, then `Ready` |

Each seller's part of a multi-seller order progresses independently. The top-level order status reflects the least-advanced seller part. Customers receive `orderId`, delivery fields, items, `totalAmount`, status, and order date.

### Admin

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/api/admin/sellers?status=pending` | Admin | List seller requests (`pending`, `approved`, or `blocked`) |
| PATCH | `/api/admin/sellers/:id/status` | Admin | Set `{status:"approved"}` or `{status:"blocked"}` |

## Testing

Run `npm test`. The API tests cover health responses, input validation, and the rule preventing public admin registration. Database-backed workflow testing requires a MongoDB instance; point `MONGODB_URI` to a disposable test database before adding such tests.