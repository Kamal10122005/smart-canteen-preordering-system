# 🍽️ SmartBite — Smart Canteen Pre-Ordering System

A full-stack canteen pre-ordering web application with:
- **Frontend**: HTML5, CSS3, Vanilla JavaScript
- **Backend**: Java Servlets (Jakarta EE / Tomcat)
- **Database**: MySQL (SQL)

---

## 📁 Project Structure

```
canteen-system/
├── frontend/
│   └── index.html           ← Complete frontend (HTML + CSS + JS)
├── backend/
│   └── src/main/java/com/canteen/
│       ├── model/
│       │   ├── MenuItem.java
│       │   ├── Order.java
│       │   └── User.java
│       ├── dao/
│       │   ├── MenuItemDAO.java
│       │   ├── OrderDAO.java
│       │   └── UserDAO.java
│       ├── servlet/
│       │   ├── MenuServlet.java   → GET/POST /api/menu
│       │   ├── OrderServlet.java  → GET/POST/PUT/DELETE /api/orders
│       │   └── AuthServlet.java   → POST /api/auth
│       └── util/
│           ├── DBConnection.java
│           └── CORSFilter.java
└── database/
    └── schema.sql               ← Tables + seed data
```

---

## ⚙️ Setup Instructions

### 1. Database Setup (MySQL)
```sql
mysql -u root -p < database/schema.sql
```
Update `DBConnection.java` with your MySQL credentials:
```java
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

### 2. Backend Setup (Java / Tomcat)

**Requirements:**
- Java JDK 11+
- Apache Tomcat 9+
- MySQL JDBC Driver (mysql-connector-j-8.x.jar)

**Dependencies (add to pom.xml or lib/):**
```xml
<dependency>
  <groupId>mysql</groupId>
  <artifactId>mysql-connector-java</artifactId>
  <version>8.0.33</version>
</dependency>
<dependency>
  <groupId>javax.servlet</groupId>
  <artifactId>javax.servlet-api</artifactId>
  <version>4.0.1</version>
  <scope>provided</scope>
</dependency>
<!-- Recommended: BCrypt for password hashing -->
<dependency>
  <groupId>org.mindrot</groupId>
  <artifactId>jbcrypt</artifactId>
  <version>0.4</version>
</dependency>
```

**Deploy:**
1. Build WAR: `mvn clean package`
2. Copy `canteen.war` to Tomcat's `webapps/` folder
3. Start Tomcat: `./bin/startup.sh`
4. Backend runs at: `http://localhost:8080/canteen/`

### 3. Frontend Setup

The frontend is a **single HTML file** — just open it in a browser or serve via Tomcat's `webapps/canteen/` folder.

To change the backend URL, edit this line in `index.html`:
```javascript
const API_BASE = 'http://localhost:8080/canteen/api';
```

---

## 🔌 REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/menu` | All menu items |
| GET | `/api/menu?cat=1` | Items by category |
| GET | `/api/menu?search=dosa` | Search items |
| POST | `/api/menu` | Add menu item (admin) |
| GET | `/api/orders` | All orders (admin) |
| GET | `/api/orders?userId=1` | User's orders |
| GET | `/api/orders?id=5` | Order details |
| POST | `/api/orders` | Place new order |
| PUT | `/api/orders?id=5&status=ready` | Update status |
| DELETE | `/api/orders?id=5&userId=1` | Cancel order |
| POST | `/api/auth?action=login` | Login |
| POST | `/api/auth?action=register` | Register |
| POST | `/api/auth?action=logout` | Logout |

---

## 🎯 Features

### Student/User
- ✅ Browse menu by category
- ✅ Search and filter (veg only)
- ✅ Add items to cart, adjust quantities
- ✅ Pre-order with scheduled pickup time
- ✅ View order history and status
- ✅ Cancel pending orders

### Admin
- ✅ Dashboard with order statistics
- ✅ View all orders in real time
- ✅ Update order status (pending → confirmed → preparing → ready → completed)

### Demo Mode
- The frontend works **without the backend** using built-in demo data
- All 19 menu items are displayed immediately
- Login with any email/password in demo mode
- Use `admin@...` email to unlock the Admin tab

---

## 🔐 Default Credentials (Demo)
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@canteen.com | admin123 |
| Student | student@test.com | student123 |

---

## 🚀 Production Notes
1. Replace placeholder password hashing with BCrypt
2. Add JWT-based authentication for stateless API
3. Use connection pooling (HikariCP) instead of singleton connection
4. Add input validation and prepared statement sanitization (already done in DAOs)
5. Enable HTTPS on Tomcat for production
