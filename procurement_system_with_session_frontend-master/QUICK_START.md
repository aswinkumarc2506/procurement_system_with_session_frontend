# Quick Start Guide - Procurement System

## Prerequisites

- **JDK 21 LTS** or higher
- **Maven 3.8+** 
- **MySQL 8.0+** running locally
- **Port 8080** available

---

## 1️⃣ Database Setup

### Create Database
```sql
CREATE DATABASE IF NOT EXISTS procurement_db;
USE procurement_db;
```

### MySQL Connection
- **Host**: localhost:3306
- **Database**: procurement_db
- **Username**: root
- **Password**: aswin

> The application will automatically create tables using Hibernate DDL

---

## 2️⃣ Run Application

### Using Maven
```bash
cd procurement_system_with_session_frontend-master
./mvnw spring-boot:run
```

### Or Build & Run JAR
```bash
./mvnw clean package
java -jar target/procurement-0.0.1-SNAPSHOT.jar
```

### Expected Output
```
[INFO] BUILD SUCCESS
[INFO] Procurment Application started successfully
[INFO] Database initialized with tables
[INFO] Default users created: admin, manager, employee
```

---

## 3️⃣ Access Application

### URL
```
http://localhost:8080/login
```

### Demo Credentials

| Role | Username | Password | Permissions |
|------|----------|----------|------------|
| Admin | admin | admin123 | Full access to all modules |
| Manager | manager | manager123 | Can manage procurement modules |
| Employee | employee | employee123 | Can create requisitions |

---

## 4️⃣ Module Overview

### 📦 Vendor Module
- **URL**: `/vendor`
- **Features**: Manage vendor information, contact details, status
- **Forms**: Create/Edit vendor details
- **Actions**: View, Edit, Delete
- **Data Display**: Name, Email, Contact, Address, Status

### 📋 Requisition Module
- **URL**: `/requisition`
- **Features**: Request items with quantity, amount, priority, required date
- **Forms**: Create/Edit requisition with detailed specifications
- **Actions**: View, Edit, Delete
- **Statuses**: Draft, Pending Approval, Approved, Rejected

### 📄 Purchase Order Module
- **URL**: `/purchase-order`
- **Features**: Create POs from vendor requisitions
- **Forms**: Create/Edit with vendor selection and item description
- **Actions**: View, Edit, Delete
- **Tracking**: PO number, amount, delivery date, status

### ✅ Approval Module
- **URL**: `/approval`
- **Features**: Review and approve/reject requisitions and POs
- **Workflow**: Pending → Approved/Rejected
- **Actions**: Approve with comments, Reject with reason

### 📊 Dashboard
- **URL**: `/dashboard` (default after login)
- **Features**: Quick access to all modules
- **Statistics**: Count of items in each module
- **Navigation**: Cards with module links

---

## 5️⃣ Navigation Guide

### From Login Page
1. Enter credentials (use admin/admin123)
2. Click "Sign In"
3. Redirects to Dashboard

### From Dashboard
1. See 4 module cards: Vendors, Requisitions, Purchase Orders, Approvals
2. Click any card to enter that module
3. Or use navigation bar at top

### Within Each Module
1. **List View**
   - See all items in table
   - Click "Create New" to add item
   - Click "Edit" button to modify
   - Click "Delete" to remove (with confirmation)

2. **Create/Edit Form**
   - Fill in required fields (marked with *)
   - Set status and additional details
   - Click "Save" or "Create"
   - Redirects back to list on success

---

## 6️⃣ First Time Setup Checklist

- [ ] Install JDK 21
- [ ] Install Maven 3.8+
- [ ] Install MySQL 8.0+
- [ ] Create procurement_db database
- [ ] Verify credentials in application.properties
- [ ] Run `./mvnw clean install`
- [ ] Start application with `./mvnw spring-boot:run`
- [ ] Open http://localhost:8080/login
- [ ] Login with demo credentials
- [ ] Test creating vendor, requisition, and PO

---

## 7️⃣ Working with Forms

### Vendor Form
```
Vendor Name*        : e.g., "ABC Corporation"
Email*              : e.g., "vendor@company.com"
Contact Number*     : e.g., "+1-800-123-4567"
Address*            : e.g., "123 Business St, City, State"
Status              : Active / Inactive
```

### Requisition Form
```
Item Description*   : e.g., "Office Supplies"
Quantity*           : e.g., "100"
Priority*           : Low / Medium / High / Urgent
Estimated Amount*   : e.g., "1500.00"
Required By Date*   : e.g., "2025-02-15"
Department          : e.g., "Production"
Description         : Additional specs or notes
Status              : Draft / Pending Approval / Approved / Rejected
```

### Purchase Order Form
```
Vendor*             : Select from dropdown
PO Number*          : e.g., "PO-2025-001"
PO Date*            : e.g., "2025-01-15"
Description/Items*  : e.g., "100x Office Chair, 50x Desk Lamp"
Total Amount*       : e.g., "5000.00"
Expected Delivery   : e.g., "2025-02-20"
Status              : Pending / Approved / Rejected
Notes               : Additional notes
```

---

## 8️⃣ Troubleshooting

### Application won't start
```
ERROR: Connection refused to localhost:3306
→ Ensure MySQL is running: mysql -u root -p
```

### Database not found
```
ERROR: Database 'procurement_db' doesn't exist
→ Create it: CREATE DATABASE procurement_db;
```

### Tables not created
```
ERROR: Table 'vendor' doesn't exist
→ Check application.properties has ddl-auto=create-drop or update
→ Restart application
```

### Can't login with demo credentials
```
ERROR: User not found
→ Wait 10 seconds after startup for DataInitializer to complete
→ Check console: should see "✓ User created: admin"
```

### Port 8080 already in use
```
ERROR: Address already in use :8080
→ Kill process: netstat -ano | findstr :8080
→ Or change port in application.properties
```

### Maven build fails
```
ERROR: Build failure
→ Run: ./mvnw clean install -DskipTests
→ Check JDK version: javac -version (should be 21+)
```

---

## 9️⃣ Testing Workflow

### Test 1: Create Vendor
1. Go to `/vendor`
2. Click "Create New Vendor"
3. Fill in form:
   - Name: "Test Vendor Co"
   - Email: "test@vendor.com"
   - Contact: "+1-555-1234"
   - Address: "123 Test St"
4. Click "Create Vendor"
5. ✅ Should see new vendor in list

### Test 2: Create Requisition
1. Go to `/requisition`
2. Click "Create New Requisition"
3. Fill in form:
   - Item: "Test Item"
   - Quantity: 50
   - Priority: Medium
   - Estimated Amount: 2500
   - Required By: 2025-02-28
4. Click "Create Requisition"
5. ✅ Should see new requisition in list

### Test 3: Create Purchase Order
1. Go to `/purchase-order`
2. Click "Create New PO"
3. Fill in form:
   - Select vendor from dropdown
   - PO Number: "PO-2025-TEST"
   - PO Date: Today
   - Description: "Test Items"
   - Total Amount: 5000
4. Click "Create Purchase Order"
5. ✅ Should see new PO in list

### Test 4: Edit/Delete
1. In any list (vendor, requisition, PO)
2. Click "Edit" - modify and save
3. ✅ Changes should reflect in list
4. Click "Delete" - confirm
5. ✅ Item should be removed from list

---

## 🔟 Application Configuration

### application.properties
```properties
# Server
server.port=8080
server.servlet.context-path=/

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/procurement_db
spring.datasource.username=root
spring.datasource.password=aswin
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Hibernate
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Application
spring.application.name=Procurement Application
spring.devtools.restart.enabled=true
```

---

## 1️⃣1️⃣ API Endpoints Reference

### REST API - Vendor
```
GET     /api/vendor/all                    - Get all vendors
POST    /api/vendor/create                 - Create vendor
GET     /api/vendor/{id}                   - Get specific vendor
PUT     /api/vendor/update/{id}            - Update vendor
DELETE  /api/vendor/delete/{id}            - Delete vendor
```

### REST API - Requisition
```
POST    /api/procurement/requisition       - Create requisition
GET     /api/procurement/requisition       - Get all requisitions
PATCH   /api/procurement/requisition/{id}  - Update status
```

### REST API - Purchase Order
```
POST    /api/procurement/purchase-order/create    - Create PO
GET     /api/procurement/purchase-order/all       - Get all POs
GET     /api/procurement/purchase-order/{id}      - Get specific PO
PATCH   /api/procurement/purchase-order/update-status/{id} - Update status
```

---

## 1️⃣2️⃣ Directory Structure

```
procurement_system_with_session_frontend-master/
├── src/
│   ├── main/
│   │   ├── java/com/procurement/procurement/
│   │   │   ├── controller/
│   │   │   │   ├── auth/          (Login controller)
│   │   │   │   ├── procurement/   (Vendor, Requisition, PO controllers)
│   │   │   │   ├── report/        (Reporting)
│   │   │   │   ├── vendor/        (Vendor controller)
│   │   │   │   └── web/           (Web controllers)
│   │   │   ├── entity/            (JPA entities)
│   │   │   ├── repository/        (Database repositories)
│   │   │   ├── service/           (Business logic)
│   │   │   ├── security/          (Spring Security)
│   │   │   └── ProcurementApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── templates/         (HTML templates)
│   │       ├── static/            (CSS, JS, images)
│   │       └── jasper/            (Report templates)
│   └── test/
│       └── java/...              (Unit tests)
├── pom.xml                        (Maven configuration)
├── mvnw & mvnw.cmd               (Maven wrapper)
└── IMPLEMENTATION_SUMMARY.md     (This guide)
```

---

## Notes

- Default user/role creation happens automatically on first startup
- Database schema is auto-generated by Hibernate
- All passwords are encrypted using BCrypt
- Session timeout is set to 30 minutes by default
- File upload size limit: 10MB

---

**For additional help**, check the IMPLEMENTATION_SUMMARY.md file or review the console logs when starting the application.

**Last Updated**: January 2025  
**Version**: 1.0.0
