package br.com.yacatecuhtli.domain.entry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import br.com.yacatecuhtli.domain.entry.calculator.EntryCalculator;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.domain.payment.terms.PaymentTerms;

class EntryTaxTests {

    @Test
    void shouldKeepTheFractionOfTheTaxRate() {
        assertEquals(new BigDecimal("25.00"), taxOf("2.5"));
        assertEquals(new BigDecimal("5.00"), taxOf("0.5"));
    }

    private BigDecimal taxOf(String percentage) {
        PaymentTerms terms = new PaymentTerms();
        terms.setTax(new BigDecimal(percentage));
        PaymentType paymentType = new PaymentType();
        paymentType.setTerms(terms);
        Entry entry = new Entry();
        entry.setPaymentType(paymentType);
        entry.setGrossValue(new BigDecimal("1000"));
        return new EntryCalculator(entry).calculateTaxValue();
    }
}
