package com.example.rapicon.MaterialSupply.Controller;

import com.example.rapicon.MaterialSupply.DTO.OrderRequest;
import com.example.rapicon.MaterialSupply.DTO.OrderResponse;
import com.example.rapicon.MaterialSupply.Entity.MaterialOrder;
import com.example.rapicon.MaterialSupply.Service.MaterialOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MaterialOrderController {

    private final MaterialOrderService orderService;

    @PostMapping("/material/order/{userId}")
    public ResponseEntity<OrderResponse> placeOrder(@PathVariable("userId") Long userId,
                                                    @RequestHeader("Idempotency-Key") String key,
                                                    @Valid @RequestBody OrderRequest request){
        try{
            return ResponseEntity.ok(orderService.placeOrder(userId, key, request));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/material/orders")
    public ResponseEntity<Page<MaterialOrder>> getOrders(@RequestParam("page") int page,
                                                         @RequestParam("size") int size){
        try {
            return ResponseEntity.ok(orderService.getOrders(page, size));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }



}
