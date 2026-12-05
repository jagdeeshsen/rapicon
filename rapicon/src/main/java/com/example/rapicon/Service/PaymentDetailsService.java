package com.example.rapicon.Service;

import com.example.rapicon.DTO.PaymentDetailDTO;
import com.example.rapicon.Models.Installments;
import com.example.rapicon.Models.Order;
import com.example.rapicon.Models.PaymentDetails;
import com.example.rapicon.Repository.OrderRepo;
import com.example.rapicon.Repository.PaymentDetailsRepo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentDetailsService {

    private final PaymentDetailsRepo paymentDetailsRepo;
    private final OrderRepo orderRepo;
    private final OrderService orderService;
    private final TransactionNotificationService transactionNotificationService;


    @Transactional
    public PaymentDetails createPayment(boolean firstPayment, Map<String, Object> paymentData) {

        ObjectMapper mapper = new ObjectMapper();

        Long orderId = Long.parseLong(paymentData.get("orderId").toString());

        String merchantOrderId = (String) paymentData.get("merchantOrderId");
        String phonePeOrderId = (String) paymentData.get("phonePeOrderId");
        String paymentState = (String) paymentData.get("paymentState");

        Long amount = ((Number) paymentData.get("amount")).longValue();

        List<PaymentDetailDTO> paymentDetailList =
                mapper.convertValue(
                        paymentData.get("paymentDetails"),
                        new TypeReference<List<PaymentDetailDTO>>() {}
                );

        // 1. Validate payment details
        if (paymentDetailList == null || paymentDetailList.isEmpty()) {
            throw new RuntimeException("Payment details not found");
        }

        // Only process successful payments
        if (!"COMPLETED".equalsIgnoreCase(paymentState)) {
            throw new RuntimeException("Payment is not successful");
        }

        // 2. Fetch order
        Order order = orderService.getOrderById(orderId);

        // 3. Validate order payment status
        if (order.getPaymentStatus() == Order.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Order payment already completed");
        }

        // 4. Determine expected payment amount
        BigDecimal savedAmount;

        if (order.getTotalInstallments() == 1) {
            // Full payment
            savedAmount = order.getTotalAmount();
        } else {
            // Installment payment
            savedAmount = order.getInstallmentAmount();
        }

        // 5. Verify amount (PhonePe amount is in paise)
        BigDecimal amountInPaisa =
                savedAmount.multiply(BigDecimal.valueOf(100));

        if (amountInPaisa.compareTo(BigDecimal.valueOf(amount)) != 0) {
            throw new RuntimeException("Amount mismatch");
        }

        // 6. Calculate paid amount
        BigDecimal previousPaidAmount = order.getPaidAmount() != null
                ? order.getPaidAmount()
                : BigDecimal.ZERO;

        BigDecimal paidAmount = previousPaidAmount.add(savedAmount);

        // Prevent overpayment
        if (paidAmount.compareTo(order.getTotalAmount()) > 0) {
            throw new RuntimeException("Payment exceeds order total amount");
        }

        order.setPaidAmount(paidAmount);

        // 7. Update payment and order status
        boolean fullyPaid =
                paidAmount.compareTo(order.getTotalAmount()) >= 0;

        if (fullyPaid) {
            order.setPaymentStatus(Order.PaymentStatus.COMPLETED);
            order.setOrderStatus(Order.OrderStatus.COMPLETED);
        } else {
            order.setPaymentStatus(Order.PaymentStatus.PARTIALLY_PAID);
            order.setOrderStatus(Order.OrderStatus.PROCESSING);
        }

        // 8. Get PhonePe payment details
        PaymentDetailDTO details = paymentDetailList.get(0);

        PaymentDetails pd = new PaymentDetails();

        pd.setOrderId(orderId);
        pd.setPhonePeOrderId(phonePeOrderId);

        pd.setAmount(
                details.getAmount().divide(BigDecimal.valueOf(100))
        );

        pd.setPaymentMode(details.getPaymentMode());
        pd.setState(details.getState());
        pd.setTransactionId(details.getTransactionId());
        pd.setFeeAmount(details.getFeeAmount());

        pd.setPayableAmount(
                details.getPayableAmount().divide(BigDecimal.valueOf(100))
        );

        pd.setCreatedAt(details.getTimestamp());

        // 9. Update installment only for installment orders
        if (order.getTotalInstallments() > 1) {

            List<Installments> installmentsList = order.getInstallmentsList();

            if (installmentsList == null || installmentsList.isEmpty()) {
                throw new RuntimeException("Installments not found");
            }

            installmentsList.sort(
                    Comparator.comparingInt(Installments::getInstallmentNumber)
            );

            // Find the current unlocked and unpaid installment
            Installments currentInstallment = installmentsList.stream()
                    .filter(Installments::isUnlocked)
                    .filter(i -> i.getInstallmentStatus()
                            != Installments.InstallmentStatus.PAID)
                    .min(Comparator.comparingInt(
                            Installments::getInstallmentNumber
                    ))
                    .orElseThrow(() ->
                            new RuntimeException("No payable installment found")
                    );

            // Mark current installment as PAID
            LocalDateTime now = LocalDateTime.now();

            currentInstallment.setInstallmentStatus(
                    Installments.InstallmentStatus.PAID
            );

            currentInstallment.setPaidDate(now);
            currentInstallment.setUpdatedAt(now);

            // Unlock next installment if order is not fully paid
            if (!fullyPaid) {

                installmentsList.stream()
                        .filter(i -> !i.isUnlocked())
                        .filter(i -> i.getInstallmentStatus()
                                == Installments.InstallmentStatus.PENDING)
                        .min(Comparator.comparingInt(
                                Installments::getInstallmentNumber
                        ))
                        .ifPresent(next -> {
                            next.setUnlocked(true);
                            next.setUnlockedAt(now);
                            next.setUpdatedAt(now);
                        });
            }
        }

        // 10. Save payment details
        PaymentDetails savedPaymentDetails = paymentDetailsRepo.save(pd);

        // 11. Update order
        orderService.updateOrder(order);

        // 12. Send payment success notification
        transactionNotificationService.notifyPaymentSuccess(
                order.getUserId(),
                savedPaymentDetails.getId().toString(),
                savedAmount
        );

        // 13. Send order placed notification only for first payment
        if (firstPayment) {
            transactionNotificationService.notifyOrderPlaced(
                    order.getUserId(),
                    order.getId().toString()
            );
        }

        return savedPaymentDetails;
    }


    public PaymentDetails updatePayment(PaymentDetails paymentDetails){
        return paymentDetailsRepo.save(paymentDetails);
    }

    public void deleteByUserId(Long userId){
        List<Long> orderIds = orderRepo.findIdsByUserId(userId);

        if(orderIds == null || orderIds.isEmpty()){
            return ;
        }
        paymentDetailsRepo.deleteByOrderIds(orderIds);
    }
}
