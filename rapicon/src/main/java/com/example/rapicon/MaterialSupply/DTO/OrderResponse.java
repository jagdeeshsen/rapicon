package com.example.rapicon.MaterialSupply.DTO;

import com.example.rapicon.Enum.OrderStatus;
import com.example.rapicon.Enum.PaymentStatus;
import com.example.rapicon.MaterialSupply.Entity.MaterialOrder;
import com.example.rapicon.MaterialSupply.Entity.MaterialOrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
public class OrderResponse {

    private String orderNumber;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal platformFee;
    private BigDecimal gst;
    private BigDecimal grantTotal;
    private Map<String, Object> billingAddress;
    private Map<String, Object> shippingAddress;
    private String buyerGstin;
    private List<MaterialOrderItem> items;
    private Instant createdAt;

    public static OrderResponse fromEntity(MaterialOrder order){
        OrderResponse response = new OrderResponse();

        response.setOrderNumber(order.getOrderNumber());
        response.setStatus(order.getStatus());
        response.setPaymentStatus(order.getPaymentStatus());

        response.setSubtotal(order.getSubtotal());
        response.setDiscount(order.getDiscount());
        response.setGst(order.getGst());
        response.setPlatformFee(order.getPlatformFee());
        response.setGrantTotal(order.getGrandTotal());

        response.setBillingAddress(order.getBillingAddress());
        response.setShippingAddress(order.getShippingAddress());
        response.setBuyerGstin(order.getBuyerGstin());
        response.setCreatedAt(order.getCreatedAt());
        response.setItems(order.getItems());

        return response;
    }
}
