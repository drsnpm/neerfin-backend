package com.neerfin.backend.order.controller;
import com.neerfin.backend.order.dto.*;
import com.neerfin.backend.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/customer/orders")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerOrderController {
 private final OrderService service;
 public CustomerOrderController(OrderService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public OrderResponse place(@Valid @RequestBody OrderCreateRequest request,Authentication auth){return service.placeOrder(request,auth);}
 @GetMapping public OrderPageResponse list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication auth){return service.customerOrders(auth,page,size);}
 @GetMapping("/{orderId}") public OrderResponse detail(@PathVariable Long orderId,Authentication auth){return service.customerOrder(orderId,auth);}
 @PostMapping("/{orderId}/cancel") public OrderResponse cancel(@PathVariable Long orderId,Authentication auth){return service.cancelCustomerOrder(orderId,auth);}
}
