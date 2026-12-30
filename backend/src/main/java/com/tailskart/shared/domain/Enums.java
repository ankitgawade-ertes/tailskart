package com.tailskart.shared.domain;

import com.tailskart.catalog.domain.Review;
import com.tailskart.order.domain.Order;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public final class Enums {
    private Enums() {}

    public enum Pet {
        DOG, CAT, SMALL, PARENT;

        @JsonValue
        public String toValue() {
            return name().toLowerCase();
        }
    }
    public enum ProductStatus { DRAFT, ACTIVE, ARCHIVED }
    public enum OrderStatus { PENDING_PAYMENT, PLACED, PACKED, SHIPPED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED, RETURNED }
    public enum PaymentStatus { PENDING, PAID, FAILED, REFUNDED }
    public enum PaymentMethod {
        COD, RAZORPAY, MOCK;

        @JsonCreator
        public static PaymentMethod from(String v) {
            return PaymentMethod.valueOf(v.trim().toUpperCase());
        }
    }
    public enum ShippingSpeed {
        STANDARD, EXPRESS;

        @JsonCreator
        public static ShippingSpeed from(String v) {
            return ShippingSpeed.valueOf(v.trim().toUpperCase());
        }
    }
    public enum AdminRole { SUPER_ADMIN, ADMIN, STAFF }
    public enum CouponType { PERCENT, FLAT, BXGY }
    public enum ReviewStatus { PENDING, APPROVED, REJECTED }
    public enum MessageStatus { NEW, RESOLVED }
    public enum StockReason { RESTOCK, ADJUST, ORDER, CANCEL, IMPORT, EDIT }
    public enum AppointmentStatus { REQUESTED, CONFIRMED, COMPLETED, CANCELLED }
    public enum PrescriptionStatus { RECEIVED, IN_REVIEW, NEEDS_INFO, READY_FOR_PICKUP, COLLECTED, REJECTED }
    public enum PointReason { ORDER, REVIEW, REFERRAL, REDEEM, ADMIN, REVERSAL }
}
