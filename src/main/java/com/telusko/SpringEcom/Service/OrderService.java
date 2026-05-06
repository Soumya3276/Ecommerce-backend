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

@Service
/**
 * Service class responsible for handling order-related business logic in the Spring E-commerce application.
 * This service manages order placement, stock updates, and retrieval of order information.
 */
public class OrderService {

    @Autowired
    private ProductRepo productRepo;
    @Autowired
    private OrderRepo orderRepo;

    /**
     * Places a new order based on the provided order request.
     * This method performs the following steps:
     * 1. Creates a new Order entity and generates a unique order ID prefixed with "ORD".
     * 2. Sets customer details (name, email), status to "PLACED", and current date as order date.
     * 3. Iterates through each order item request:
     *    a. Retrieves the product from the database by ID, throws exception if not found.
     *    b. Updates the product's stock quantity by subtracting the ordered quantity.
     *    c. Saves the updated product back to the database.
     *    d. Creates an OrderItem with the product, quantity, calculated total price, and associates it with the order.
     * 4. Associates all order items with the order and saves the order to the database.
     * 5. Converts the saved order and its items into an OrderResponse for the client.
     *
     * @param request The order request containing customer details and order items.
     * @return An OrderResponse object containing the details of the placed order.
     * @throws RuntimeException if a product specified in the order is not found.
     */
    public OrderResponse placeOrder(OrderRequest request) {

        Order order = new Order();
        String orderId = "ORD"+ UUID.randomUUID().toString().substring(0,8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(request.customerName());
        order.setEmail(request.email());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

        List<OrderItem> orderItems = new ArrayList<>();

        for(OrderItemRequest itemRequest : request.items())
        {
            Product product = productRepo.findById(itemRequest.productId())
                    .orElseThrow(() -> new RuntimeException("Product Not Found"));
            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            productRepo.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.quantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())))
                    .order(order)
                    .build();
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepo.save(order);

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for(OrderItem item : order.getOrderItems()){
            OrderItemResponse orderItemResponse = new OrderItemResponse(
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getTotalPrice()
            );
            itemResponses.add(orderItemResponse);
        }


        OrderResponse orderResponse = new OrderResponse
                (savedOrder.getOrderId(),
                        savedOrder.getCustomerName(),
                        savedOrder.getEmail(),
                        savedOrder.getStatus(),
                        savedOrder.getOrderDate(),
                        itemResponses

        );

        return orderResponse;
    }

    /**
     * Retrieves all orders from the database and converts them into OrderResponse objects.
     * This method performs the following steps:
     * 1. Fetches all Order entities from the database using the OrderRepo.
     * 2. For each order, creates a list of OrderItemResponse objects by iterating through the order's items.
     * 3. Each OrderItemResponse includes the product name, quantity, and total price.
     * 4. Creates an OrderResponse for each order, including order ID, customer details, status, date, and item responses.
     * 5. Returns a list of all OrderResponse objects.
     *
     * @return A list of OrderResponse objects representing all orders in the system.
     */
    public List<OrderResponse> getAllOrderResponses() {
        List<Order> orders = orderRepo.findAll();
        List<OrderResponse> orderResponses = new ArrayList<>();

        for(Order order : orders)
        {

            List<OrderItemResponse> itemResponses = new ArrayList<>();

            for(OrderItem item: order.getOrderItems())
            {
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
}
