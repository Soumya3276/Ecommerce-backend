# Order Workflow Documentation

## Overview
This document explains the order placement and retrieval workflow in the Spring E-commerce application, including how the DTOs (Data Transfer Objects) are connected and the flow of data through the system.

## DTO Structure and Connections

### Request DTOs (Client → Server)

#### OrderRequest
```java
package com.telusko.SpringEcom.model.DTO;

import java.util.List;

public record OrderRequest(
    String customerName,
    String email,
    List<OrderItemRequest> items
) {
}
```
- **Purpose**: Represents the client's order request
- **Connections**:
  - Contains customer information (name, email)
  - Contains a list of `OrderItemRequest` objects for each product being ordered

**Example JSON Request:**
```json
{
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
}
```

#### OrderItemRequest
```java
package com.telusko.SpringEcom.model.DTO;

public record OrderItemRequest(
    int productId,
    int quantity
) {
}
```
- **Purpose**: Represents a single item in an order request
- **Connections**:
  - References a product by its ID
  - Specifies the quantity to order
  - Contained within `OrderRequest.items`

### Response DTOs (Server → Client)

#### OrderResponse
```java
package com.telusko.SpringEcom.model.DTO;

import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
    String orderId,
    String customerName,
    String email,
    String status,
    LocalDate orderDate,
    List<OrderItemResponse> items
) {
}
```
- **Purpose**: Represents the complete order response sent back to the client
- **Connections**:
  - Contains order metadata (ID, customer info, status, date)
  - Contains a list of `OrderItemResponse` objects for each item in the order

**Example JSON Response:**
```json
{
  "orderId": "ORD12345678",
  "customerName": "John Doe",
  "email": "john.doe@example.com",
  "status": "PLACED",
  "orderDate": "2025-12-28",
  "items": [
    {
      "productName": "iPhone 15",
      "quantity": 2,
      "totalPrice": 1999.98
    },
    {
      "productName": "Wireless Charger",
      "quantity": 1,
      "totalPrice": 49.99
    }
  ]
}
```

#### OrderItemResponse
```java
package com.telusko.SpringEcom.model.DTO;

import java.math.BigDecimal;

public record OrderItemResponse(
    String productName,
    int quantity,
    BigDecimal totalPrice
) {
}
```
- **Purpose**: Represents a single item in an order response
- **Connections**:
  - Contains product name (instead of ID for client readability)
  - Contains quantity and calculated total price
  - Contained within `OrderResponse.items`

## Entity Models

### Order Entity
```java
package com.telusko.SpringEcom.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Component
@Data
@Entity(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String orderId;
    
    private String customerName;
    private String email;
    private String status;
    private LocalDate orderDate;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems;
}
```
- **Relationships**: One-to-many with `OrderItem`

### OrderItem Entity
```java
package com.telusko.SpringEcom.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
@Entity
@Builder
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    private Product product;
    
    private int quantity;
    private BigDecimal totalPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;
}
```
- **Relationships**:
  - Many-to-one with `Product`
  - Many-to-one with `Order`

### Product Entity (Partial)
```java
package com.telusko.SpringEcom.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private String name;
    private String description;
    private String brand;
    private BigDecimal price;
    private String category;
    private Date releaseDate;
    private boolean productAvailable;
    private int stockQuantity;
    private String imageName;
    private String imageType;
    
    @Lob // Large Object Binary
    private byte[] imageData;

    public Product(int i) {
        // Constructor for testing
    }
}
```
- **Relationships**: Referenced by `OrderItem`

## Order Placement Workflow

### API Endpoint
```
POST /api/orders/place
```

### Controller Implementation
```java
package com.telusko.SpringEcom.Controller;

import com.telusko.SpringEcom.Service.OrderService;
import com.telusko.SpringEcom.model.DTO.OrderRequest;
import com.telusko.SpringEcom.model.DTO.OrderResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/orders/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.placeOrder(orderRequest);
        return new ResponseEntity<>(orderResponse, HttpStatus.OK);
    }
}
```

### Step-by-Step Process

1. **Client Request**
   - Client sends `OrderRequest` with customer details and list of items
   - Each item specifies `productId` and `quantity`

2. **Controller Layer**
   - `OrderController.placeOrder()` receives the request
   - Calls `OrderService.placeOrder(request)`

3. **Service Layer - Order Creation**
   ```java
   // Create new Order entity
   Order order = new Order();
   String orderId = "ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
   order.setOrderId(orderId);
   order.setCustomerName(request.customerName());
   order.setEmail(request.email());
   order.setStatus("PLACED");
   order.setOrderDate(LocalDate.now());
   ```

4. **Service Layer - Item Processing**
   ```java
   List<OrderItem> orderItems = new ArrayList<>();
   
   for (OrderItemRequest itemRequest : request.items()) {
       // Retrieve product from database
       Product product = productRepo.findById(itemRequest.productId())
               .orElseThrow(() -> new RuntimeException("Product Not Found"));
       
       // Update product stock
       product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
       productRepo.save(product);
       
       // Create OrderItem
       OrderItem orderItem = OrderItem.builder()
               .product(product)
               .quantity(itemRequest.quantity())
               .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())))
               .order(order)
               .build();
       orderItems.add(orderItem);
   }
   ```

5. **Service Layer - Persistence**
   ```java
   order.setOrderItems(orderItems);
   Order savedOrder = orderRepo.save(order);
   ```

6. **Service Layer - Response Creation**
   ```java
   List<OrderItemResponse> itemResponses = new ArrayList<>();
   for (OrderItem item : order.getOrderItems()) {
       OrderItemResponse orderItemResponse = new OrderItemResponse(
               item.getProduct().getName(),
               item.getQuantity(),
               item.getTotalPrice()
       );
       itemResponses.add(orderItemResponse);
   }

   OrderResponse orderResponse = new OrderResponse(
           savedOrder.getOrderId(),
           savedOrder.getCustomerName(),
           savedOrder.getEmail(),
           savedOrder.getStatus(),
           savedOrder.getOrderDate(),
           itemResponses
   );
   ```

7. **Response**
   - Return `OrderResponse` to client

### Data Flow Diagram
```
OrderRequest (DTO)
├── customerName
├── email
└── items: List<OrderItemRequest>
    ├── productId → Product (Entity)
    └── quantity

    ↓ OrderService.placeOrder()

Order (Entity)
├── orderId (generated)
├── customerName
├── email
├── status = "PLACED"
├── orderDate = now()
└── orderItems: List<OrderItem>
    ├── product (Product Entity)
    ├── quantity
    └── totalPrice = product.price * quantity

    ↓ Convert to Response

OrderResponse (DTO)
├── orderId
├── customerName
├── email
├── status
├── orderDate
└── items: List<OrderItemResponse>
    ├── productName
    ├── quantity
    └── totalPrice
```

## Fetch All Orders Workflow

### API Endpoint
```
GET /api/orders
```

### Controller Implementation
```java
@GetMapping("/orders")
public ResponseEntity<List<OrderResponse>> getAllOrders() {
    List<OrderResponse> responses = orderService.getAllOrderResponses();
    return new ResponseEntity<>(responses, HttpStatus.OK);
}
```

### Step-by-Step Process

1. **Client Request**
   - Client sends GET request to retrieve all orders

2. **Controller Layer**
   - `OrderController.getAllOrders()` receives the request
   - Calls `OrderService.getAllOrderResponses()`

3. **Service Layer**
   ```java
   public List<OrderResponse> getAllOrderResponses() {
       List<Order> orders = orderRepo.findAll();
       List<OrderResponse> orderResponses = new ArrayList<>();

       for (Order order : orders) {
           List<OrderItemResponse> itemResponses = new ArrayList<>();

           for (OrderItem item : order.getOrderItems()) {
               OrderItemResponse orderItemResponse = new OrderItemResponse(
                       item.getProduct().getName(),
                       item.getQuantity(),
                       item.getTotalPrice()
               );
               itemResponses.add(orderItemResponse);
           }
           
           OrderResponse orderResponse = new OrderResponse(
                   order.getOrderId(),
                   order.getCustomerName(),
                   order.getEmail(),
                   order.getStatus(),
                   order.getOrderDate(),
                   itemResponses
           );
           orderResponses.add(orderResponse);
       }

       return orderResponses;
   }
   ```

4. **Response**
   - Return `List<OrderResponse>` to client

**Example JSON Response:**
```json
[
  {
    "orderId": "ORD12345678",
    "customerName": "John Doe",
    "email": "john.doe@example.com",
    "status": "PLACED",
    "orderDate": "2025-12-28",
    "items": [
      {
        "productName": "iPhone 15",
        "quantity": 2,
        "totalPrice": 1999.98
      }
    ]
  },
  {
    "orderId": "ORD87654321",
    "customerName": "Jane Smith",
    "email": "jane.smith@example.com",
    "status": "PLACED",
    "orderDate": "2025-12-27",
    "items": [
      {
        "productName": "MacBook Pro",
        "quantity": 1,
        "totalPrice": 2499.99
      },
      {
        "productName": "Magic Mouse",
        "quantity": 1,
        "totalPrice": 99.99
      }
    ]
  }
]
```

### Data Flow Diagram
```
Database Orders
├── Order 1
│   ├── orderId, customerName, email, status, orderDate
│   └── orderItems
│       ├── OrderItem 1.1 (product, quantity, totalPrice)
│       └── OrderItem 1.2 (product, quantity, totalPrice)
└── Order 2
    └── ...

    ↓ OrderService.getAllOrderResponses()

List<OrderResponse>
├── OrderResponse 1
│   ├── orderId, customerName, email, status, orderDate
│   └── items: List<OrderItemResponse>
│       ├── OrderItemResponse 1.1 (productName, quantity, totalPrice)
│       └── OrderItemResponse 1.2 (productName, quantity, totalPrice)
└── OrderResponse 2
    └── ...
```

## Repository Layer

### OrderRepo
```java
package com.telusko.SpringEcom.Repo;

import com.telusko.SpringEcom.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepo extends JpaRepository<Order, Long> {
    // Inherits basic CRUD operations from JpaRepository
}
```

### ProductRepo
```java
package com.telusko.SpringEcom.Repo;

import com.telusko.SpringEcom.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepo extends JpaRepository<Product, Integer> {
    // Inherits basic CRUD operations from JpaRepository
}
```

## Complete Service Class

```java
package com.telusko.SpringEcom.Service;

import com.telusko.SpringEcom.Repo.OrderRepo;
import com.telusko.SpringEcom.Repo.ProductRepo;
import com.telusko.SpringEcom.model.DTO.OrderItemRequest;
import com.telusko.SpringEcom.model.DTO.OrderItemResponse;
import com.telusko.SpringEcom.model.DTO.OrderRequest;
import com.telusko.SpringEcom.model.DTO.OrderResponse;
import com.telusko.SpringEcom.model.Order;
import com.telusko.SpringEcom.model.OrderItem;
import com.telusko.SpringEcom.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service class responsible for handling order-related business logic in the Spring E-commerce application.
 * This service manages order placement, stock updates, and retrieval of order information.
 */
@Service
public class OrderService {

    @Autowired
    private ProductRepo productRepo;
    
    @Autowired
    private OrderRepo orderRepo;

    /**
     * Places a new order based on the provided order request.
     * This method creates an order entity, generates a unique order ID, processes each order item,
     * updates product stock quantities, and saves the order to the database.
     *
     * @param request The order request containing customer details and order items.
     * @return An OrderResponse object containing the details of the placed order.
     * @throws RuntimeException if a product specified in the order is not found.
     */
    public OrderResponse placeOrder(OrderRequest request) {
        // Implementation as shown in workflow steps above
        // ... (full implementation details in the workflow section)
    }

    /**
     * Retrieves all orders from the database and converts them into OrderResponse objects.
     * Each order response includes the order details and a list of order items with product information.
     *
     * @return A list of OrderResponse objects representing all orders in the system.
     */
    public List<OrderResponse> getAllOrderResponses() {
        // Implementation as shown in workflow steps above
        // ... (full implementation details in the workflow section)
    }
}
```

## Key Design Patterns

### DTO Pattern
- **Request DTOs**: Used for incoming data, contain only necessary fields
- **Response DTOs**: Used for outgoing data, contain computed/derived fields
- **Separation**: Keeps internal entity structure separate from API contracts

### Service Layer Pattern
- Business logic encapsulated in `OrderService`
- Handles entity creation, validation, and data transformation
- Controllers remain thin, focused on HTTP concerns

### Entity Relationships
- **Order → OrderItem**: One-to-many (cascade save)
- **OrderItem → Product**: Many-to-one (read-only reference)
- **OrderItem → Order**: Many-to-one (bidirectional)

## Error Handling

### Current Implementation
```java
// In OrderService.placeOrder()
Product product = productRepo.findById(itemRequest.productId())
        .orElseThrow(() -> new RuntimeException("Product Not Found"));
```
- **Product not found**: Throws `RuntimeException` with message "Product Not Found"
- **Stock management**: Automatically reduces product stock during order placement
- **No validation**: Currently no checks for negative quantities or insufficient stock

### Potential Enhancements
```java
// Suggested improvements
if (itemRequest.quantity() <= 0) {
    throw new IllegalArgumentException("Quantity must be positive");
}

if (product.getStockQuantity() < itemRequest.quantity()) {
    throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
}
```

## Database Schema

### Orders Table
```sql
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(255) UNIQUE NOT NULL,
    customer_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    order_date DATE NOT NULL
);
```

### Order Items Table
```sql
CREATE TABLE order_item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    order_id BIGINT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

### Products Table (Reference)
```sql
CREATE TABLE product (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    -- ... other fields
    stock_quantity INT NOT NULL,
    -- ... other fields
);
```

## Testing Examples

### Unit Test for OrderService
```java
@SpringBootTest
public class OrderServiceTest {

    @Autowired
    private OrderService orderService;
    
    @MockBean
    private OrderRepo orderRepo;
    
    @MockBean
    private ProductRepo productRepo;

    @Test
    public void testPlaceOrder_Success() {
        // Given
        Product product = new Product();
        product.setId(1);
        product.setName("Test Product");
        product.setPrice(BigDecimal.valueOf(100.00));
        product.setStockQuantity(10);
        
        when(productRepo.findById(1)).thenReturn(Optional.of(product));
        
        OrderRequest request = new OrderRequest(
            "John Doe", 
            "john@example.com", 
            List.of(new OrderItemRequest(1, 2))
        );
        
        // When
        OrderResponse response = orderService.placeOrder(request);
        
        // Then
        assertNotNull(response);
        assertEquals("John Doe", response.customerName());
        assertEquals(1, response.items().size());
        verify(productRepo).save(product); // Stock should be updated
    }
}
```

## API Usage Examples

### Place Order (cURL)
```bash
curl -X POST http://localhost:8080/api/orders/place \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "email": "john.doe@example.com",
    "items": [
      {"productId": 1, "quantity": 2},
      {"productId": 3, "quantity": 1}
    ]
  }'
```

### Get All Orders (cURL)
```bash
curl -X GET http://localhost:8080/api/orders \
  -H "Accept: application/json"
```

This comprehensive documentation provides both the conceptual understanding and practical implementation details of the order workflow system.</content>
<parameter name="filePath">d:\Documents\Revise_udemy\SpringEcom\order_workflow.md