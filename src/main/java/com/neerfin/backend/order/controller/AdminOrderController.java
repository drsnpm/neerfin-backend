
package com.neerfin.backend.order.controller;

import com.neerfin.backend.order.dto.*;
import com.neerfin.backend.order.enums.OrderStatus;
import com.neerfin.backend.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

 private final OrderService service;

 public AdminOrderController(OrderService service) {
  this.service = service;
 }

 @GetMapping
 public OrderPageResponse list(
         @RequestParam(required = false) OrderStatus status,
         @RequestParam(required = false) String keyword,
         @RequestParam(defaultValue = "0") int page,
         @RequestParam(defaultValue = "20") int size
 ) {
  return service.adminOrders(status, keyword, page, size);
 }

 @GetMapping("/{orderId}")
 public OrderResponse detail(@PathVariable Long orderId) {
  return service.adminOrder(orderId);
 }

 @PatchMapping("/{orderId}/status")
 public OrderResponse updateStatus(
         @PathVariable Long orderId,
         @Valid @RequestBody OrderStatusUpdateRequest request,
         Authentication auth
 ) {
  return service.updateStatus(orderId, request.status(), auth);
 }

 @PostMapping("/{orderId}/collect-cod")
 public OrderResponse collectCod(
         @PathVariable Long orderId,
         Authentication auth
 ) {
  return service.collectCod(orderId, auth);
 }
}
