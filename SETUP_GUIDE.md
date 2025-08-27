# Setup Guide: Angular Frontend + Spring Boot Backend

## Prerequisites
- Java 11 or higher
- Node.js (v16+)
- Angular CLI (`npm install -g @angular/cli`)

## Setup Instructions

### 1. Start the Spring Boot Backend (Port 8080)

```bash
cd "c:\Users\mahdi\Desktop\Saif PFA\New folder\climateapp"

# On Windows PowerShell:
./gradlew bootRun

# Or using the batch file:
./gradlew.bat bootRun
```

The backend will start on `http://localhost:8080`

**Backend Endpoints Available:**
- GET `/api/products` - Get all products
- GET `/api/products/{id}` - Get product by ID
- GET `/api/products/cheapest` - Get cheapest products
- GET `/api/products/{id}/history` - Get price history
- GET `/api/products/filter` - Get filtered products
- POST `/api/alerts` - Create price alert
- GET `/api/alerts?email=example@email.com` - Get alerts by email

### 2. Start the Angular Frontend (Port 4200)

```bash
cd "c:\Users\mahdi\Desktop\Saif PFA\New folder\frontend"

# Install dependencies if not done:
npm install

# Start development server with proxy:
npm start
```

The frontend will start on `http://localhost:4200`

### 3. Test the Connection

1. Open `http://localhost:4200` in your browser
2. Click on "Test API" in the navigation menu
3. Click "Test Products API" to verify backend connection
4. You should see either:
   - **Success**: JSON data from the backend
   - **Error**: Check console for CORS or connection issues

## Configuration Changes Made

### Angular (Frontend)
1. **Fixed proxy configuration** (`proxy.conf.json`):
   - Changed `"secure": false` for local development
   - Proxies `/api/*` requests to `http://localhost:8080`

2. **Services configured**:
   - `ApiService` uses relative `/api` URLs (proxied to backend)
   - `ProductService` handles all product-related API calls

### Spring Boot (Backend)
1. **CORS Configuration** (`CorsConfig.java`):
   - Allows requests from `http://localhost:4200`
   - Supports all required HTTP methods (GET, POST, PUT, DELETE, OPTIONS)

2. **Removed duplicate CORS config** from `application.properties`

## Troubleshooting

### Common Issues:
1. **Port conflicts**: Make sure ports 8080 and 4200 are available
2. **CORS errors**: Backend should start before frontend
3. **Module errors**: Run `npm install` in frontend folder
4. **Database connection**: Make sure MySQL is running on port 55555

### Debug Steps:
1. Check backend is running: `http://localhost:8080/api/products`
2. Check frontend proxy: Look for proxy logs in Angular dev server
3. Check browser console: Look for network errors
4. Check browser Network tab: Verify requests are being made

## Database Setup
Make sure your MySQL database is running with:
- Host: localhost:55555
- Database: climatiseurs_db
- Username: root
- Password: (empty)

If you need to change database connection, edit `application.properties`

## Next Steps
Once connection is verified:
1. Remove the test component from production
2. Add real data to your database
3. Test all CRUD operations
4. Add error handling in components





INSERT INTO price_history (product_id, price_before_discount, final_price, recorded_at)
VALUES
-- Mytek prices
(2, 1200.00, 1100.00, DATE_SUB(NOW(), INTERVAL 1 YEAR)),
(2, 1150.00, 1050.00, DATE_SUB(NOW(), INTERVAL 6 MONTH)),
(2, 1120.00, 1020.00, DATE_SUB(NOW(), INTERVAL 3 MONTH)),
-- Tunisianet prices
(2, 1250.00, 1150.00, DATE_SUB(NOW(), INTERVAL 1 YEAR)),
(2, 1220.00, 1120.00, DATE_SUB(NOW(), INTERVAL 6 MONTH)),
(2, 1190.00, 1090.00, DATE_SUB(NOW(), INTERVAL 3 MONTH));
-- ...existing code...