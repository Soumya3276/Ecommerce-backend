# Spring E-Commerce Application

## Project Overview

Spring E-Commerce is a RESTful web application built with Spring Boot that provides a complete e-commerce platform for managing products and orders. The application allows users to browse products, place orders, and manage inventory with a clean, layered architecture and modern API design.

**Current Version**: 0.0.1-SNAPSHOT  
**Java Version**: 21  
**Spring Boot Version**: 3.5.0

---

## Architecture Overview

The application follows a **layered architecture** pattern with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────┐
│                      REST API Layer                      │
│              (Controllers - HTTP Endpoints)              │
└──────────────────┬──────────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────────┐
│                   Business Logic Layer                   │
│            (Services - Order & Product Logic)            │
└──────────────────┬──────────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────────┐
│                  Data Access Layer                       │
│          (Repositories - Database Operations)            │
└──────────────────┬──────────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────────┐
│                    Database Layer                        │
│              (MySQL - Entity Persistence)                │
└─────────────────────────────────────────────────────────┘
```

### Layer Components

#### 1. **Controller Layer** (`Controller/`)
- `OrderController` - Handles order placement, retrieval, and management
- `ProductController` - Manages product information and inventory
- `HelloController` - Welcome/health check endpoint

#### 2. **Service Layer** (`Service/`)
- `OrderService` - Business logic for order processing, stock management, and order retrieval
- `ProductService` - Product management and availability checks

#### 3. **Data Access Layer** (`Repo/`)
- `OrderRepo` - JPA repository for Order entities
- `ProductRepo` - JPA repository for Product entities

#### 4. **Model Layer** (`model/`)
- `Order` - Core order entity
- `OrderItem` - Individual items within an order
- `Product` - Product catalog entity
- **DTO Subpackage** (`model/DTO/`)
  - `OrderRequest` - Client order submission
  - `OrderResponse` - Server order response
  - `OrderItemRequest` - Order item request details
  - `OrderItemResponse` - Order item response details

#### 5. **Configuration** (`config/`)
- `SwaggerConfig` - OpenAPI/Swagger documentation setup

---

## Tech Stack

| Component | Technology |
|-----------|-----------|
| **Framework** | Spring Boot 3.5.0 |
| **Build Tool** | Maven |
| **Language** | Java 21 |
| **Database** | MySQL |
| **ORM** | Spring Data JPA |
| **API Documentation** | SpringDoc OpenAPI (Swagger UI) |
| **REST API** | Spring Web MVC |

### Key Dependencies
- `spring-boot-starter-web` - RESTful web services
- `spring-boot-starter-data-jpa` - Database access and ORM
- `mysql-connector-j` - MySQL database driver
- `springdoc-openapi` - API documentation

---

## Project Structure

```
SpringEcom/
├── src/
│   ├── main/
│   │   ├── java/com/telusko/SpringEcom/
│   │   │   ├── SpringEcomApplication.java          # Main entry point
│   │   │   ├── Controller/
│   │   │   │   ├── HelloController.java
│   │   │   │   ├── OrderController.java             # Order endpoints
│   │   │   │   └── ProductController.java           # Product endpoints
│   │   │   ├── Service/
│   │   │   │   ├── OrderService.java                # Order business logic
│   │   │   │   └── ProductService.java              # Product business logic
│   │   │   ├── Repo/
│   │   │   │   ├── OrderRepo.java                   # Order data access
│   │   │   │   └── ProductRepo.java                 # Product data access
│   │   │   ├── model/
│   │   │   │   ├── Order.java
│   │   │   │   ├── OrderItem.java
│   │   │   │   ├── Product.java
│   │   │   │   └── DTO/
│   │   │   │       ├── OrderItemRequest.java
│   │   │   │       ├── OrderItemResponse.java
│   │   │   │       ├── OrderRequest.java
│   │   │   │       └── OrderResponse.java
│   │   │   └── config/
│   │   │       └── SwaggerConfig.java               # API documentation
│   │   └── resources/
│   │       └── application.properties               # Configuration
│   └── test/
│       └── java/com/telusko/SpringEcom/
│           └── SpringEcomApplicationTests.java
├── pom.xml                                          # Maven configuration
├── order_workflow.md                                # Detailed workflow documentation
└── README.md                                        # This file
```

---

## API Endpoints

### Order Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders/place` | Place a new order |
| `GET` | `/api/orders` | Retrieve all orders |

### Product Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/products` | Add a new product |
| `GET` | `/api/products` | Retrieve all products |

---

## Order Workflow

For a comprehensive explanation of the order placement workflow, DTO structure, and data flow through the system, please refer to:

📖 [Order Workflow Documentation](order_workflow.md)

This document includes:
- Detailed DTO structure and relationships
- Complete order placement process
- Example JSON requests and responses
- Step-by-step workflow diagrams
- Stock management logic

---

## Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.6+
- MySQL 8.0+

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SpringEcom
   ```

2. **Configure Database**
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/spring_ecom
   spring.datasource.username=root
   spring.datasource.password=your_password
   spring.jpa.hibernate.ddl-auto=update
   ```

3. **Build the Project**
   ```bash
   mvn clean install
   ```

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```
   
   The application will start at `http://localhost:8080`

---

## API Documentation

Once the application is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## Example Usage

### Place an Order

```bash
curl -X POST http://localhost:8080/api/orders/place \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "email": "john.doe@example.com",
    "items": [
      {
        "productId": 1,
        "quantity": 2
      },
      {
        "productId": 3,
        "quantity": 1
      }
    ]
  }'
```

### Retrieve All Orders

```bash
curl -X GET http://localhost:8080/api/orders
```

---

## Key Features

✅ **RESTful API** - Clean, standards-based API design  
✅ **Automatic Stock Management** - Updates inventory when orders are placed  
✅ **Order Tracking** - Generate unique order IDs and track status  
✅ **API Documentation** - Interactive Swagger UI for testing endpoints  
✅ **Data Validation** - Request validation using DTOs  
✅ **CORS Support** - Cross-origin requests enabled  
✅ **JPA/Hibernate ORM** - Powerful object-relational mapping  

---

## Development

### File Organization
- **Controllers**: Handle HTTP requests and responses
- **Services**: Contain business logic and orchestration
- **Repositories**: Manage database operations using Spring Data JPA
- **Models**: Define entity structures and DTOs
- **Config**: Application configuration and setup

### Building & Testing
```bash
# Clean build
mvn clean install

# Run tests
mvn test

# Package as JAR
mvn package
```

---

## Database Schema

The application creates the following primary entities:

- **Product** - Product catalog with id, name, description, price, and stock quantity
- **Order** - Order records with id, customer info, status, and order date
- **OrderItem** - Line items in an order, linking products to orders

---

## Configuration

Key configuration options in `application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/spring_ecom
spring.datasource.username=root
spring.datasource.password=password

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Server Configuration
server.port=8080
```

---

## License

This is a demo project for educational purposes.

---

## Additional Resources

- [Order Workflow Documentation](order_workflow.md) - Deep dive into order processing and DTOs
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [OpenAPI/Swagger Documentation](https://springdoc.org/)

---

**Last Updated**: May 2026
