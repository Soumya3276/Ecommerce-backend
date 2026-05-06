package com.telusko.SpringEcom.Controller;


import com.telusko.SpringEcom.Service.OrderService;
import com.telusko.SpringEcom.model.DTO.OrderRequest;
import com.telusko.SpringEcom.model.DTO.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
@Tag(name = "Order APIs", description = "Read, Update, Delete orders")
public class OrderController {

    @Autowired
    private OrderService orderService;


    @PostMapping("/orders/place")
    @Operation(summary = "place orders")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest)
    {
        OrderResponse orderResponse = orderService.placeOrder(orderRequest);
        return new ResponseEntity<>(orderResponse, HttpStatus.OK);
    }

    @GetMapping("/orders")
    @Operation(summary = "get all orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders()
    {
        List<OrderResponse> responses = orderService.getAllOrderResponses();
        return new ResponseEntity<>(responses,HttpStatus.OK);
    }
}
