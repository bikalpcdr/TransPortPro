package com.transport.shared.dto.event;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
public class PaymentInitiatedEvent extends BaseEvent {
    private Long bookingId;
    private Long userId;
    private Double amount;
    private String currency = "INR";
    private PaymentMethod paymentMethod; // UPI, CARD, NET_BANKING, COD
    private String paymentGateway; //TODO INTEGRATE LATER RAZORPAY, STRIPE, PAYTM
    private String customerEmail;
    private String customerPhone;

    public enum PaymentMethod{
        UPI, CARD, NET_BANKING, COD, E_SEWA, kHALIT
    }
}
