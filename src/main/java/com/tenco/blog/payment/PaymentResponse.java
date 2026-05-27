package com.tenco.blog.payment;

import lombok.Builder;
import lombok.Data;

public class PaymentResponse {

    @Data
    public static class PrepareDTO {
        private String storeId;
        private String channelKey;
        private String paymentId;
        private Integer amount;

        @Builder
        public PrepareDTO(String storeId, String channelKey, String paymentId, Integer amount) {
            this.storeId = storeId;
            this.channelKey = channelKey;
            this.paymentId = paymentId;
            this.amount = amount;
        }
    }
}
