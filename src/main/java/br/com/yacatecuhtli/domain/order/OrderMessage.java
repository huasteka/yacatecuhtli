package br.com.yacatecuhtli.domain.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/** What huitzilopochtli says about a sale or a purchase. A cancel carries only type, action, id and user. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderMessage(
        String type,
        String action,
        Integer id,
        String code,
        @JsonProperty("user_id") Integer userId,
        @JsonProperty("payment_type_id") Integer paymentTypeId,
        @JsonProperty("gross_value") BigDecimal grossValue,
        BigDecimal discount) {
}
