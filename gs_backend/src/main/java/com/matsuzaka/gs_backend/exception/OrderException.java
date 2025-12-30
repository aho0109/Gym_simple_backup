package com.matsuzaka.gs_backend.exception;

/**
 * 訂單相關業務異常
 */
public class OrderException extends RuntimeException {

    public OrderException(String message) {
        super(message);
    }

    public OrderException(String message, Throwable cause) {
        super(message, cause);
    }

    // 具體的異常類型
    public static class PlanNotFoundException extends OrderException {
        public PlanNotFoundException() {
            super("票券方案不存在");
        }
    }

    public static class PlanNotActiveException extends OrderException {
        public PlanNotActiveException() {
            super("此方案已下架");
        }
    }

    public static class HasActiveTicketException extends OrderException {
        public HasActiveTicketException(String facility) {
            super("您在" + facility + "已有有效票券，無需重複購買");
        }
    }

    public static class InsufficientPointsException extends OrderException {
        public InsufficientPointsException() {
            super("點數餘額不足");
        }
    }

    public static class ExcessiveRedemptionException extends OrderException {
        public ExcessiveRedemptionException() {
            super("折抵點數不可超過商品原價");
        }
    }

    public static class DuplicatePendingOrderException extends OrderException {
        public DuplicatePendingOrderException() {
            super("您已有一筆待付款訂單，請勿重複操作");
        }
    }

    public static class OrderNotFoundException extends OrderException {
        public OrderNotFoundException() {
            super("訂單不存在");
        }
    }

    public static class UnauthorizedOrderAccessException extends OrderException {
        public UnauthorizedOrderAccessException() {
            super("無權操作此訂單");
        }
    }

    public static class InvalidOrderStatusException extends OrderException {
        public InvalidOrderStatusException(String message) {
            super(message);
        }
    }

    public static class OrderExpiredException extends OrderException {
        public OrderExpiredException() {
            super("訂單已過期");
        }
    }
}

