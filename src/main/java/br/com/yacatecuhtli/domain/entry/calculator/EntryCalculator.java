package br.com.yacatecuhtli.domain.entry.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryMessageCode;
import br.com.yacatecuhtli.domain.entry.execute.EntryExecutionJson;

public class EntryCalculator {
	private Entry entry;

	public EntryCalculator(Entry entry) {
		this.entry = entry;
	}

	/**
	 * A new entry from a client: only the server decides its net value and its
	 * execution and reversal dates.
	 */
	public static void priceNewEntry(Entry entry) {
		EntryCalculator calculator = new EntryCalculator(entry);
		BigDecimal tax = calculator.calculateTaxValue();
		BigDecimal netValue = calculator.calculateNetValue(entry.getAddition(), entry.getDiscount(), tax);
		if (netValue.signum() < 0) {
			throw new BusinessRuleException(EntryMessageCode.ENTRY_NET_VALUE_LESS_THAN_ZERO);
		}
		entry.setTax(tax);
		entry.setNetValue(netValue);
		entry.setExecutedAt(null);
		entry.setReversedAt(null);
	}

	public static CalculatedEntry processEntry(Entry entry, EntryExecutionJson entryExecution) {
		EntryCalculator entryCalculator = new EntryCalculator(entry);
		BigDecimal tax = entryCalculator.calculateTaxValue();
		// what the request leaves out stays as it was scheduled
		BigDecimal addition = Optional.ofNullable(entryExecution.getAddition()).orElse(entry.getAddition());
		BigDecimal discount = Optional.ofNullable(entryExecution.getDiscount()).orElse(entry.getDiscount());
		BigDecimal netValue = entryCalculator.calculateNetValue(addition, discount, tax);
		return CalculatedEntry.builder()
				.entryId(entry.getId())
				.addition(addition)
				.discount(discount)
				.tax(tax)
				.netValue(netValue)
				.build();
	}

	public BigDecimal calculateTaxValue() {
		if (getEntry().getPaymentType().hasPaymentTerms()) {
			BigDecimal tax = convertPercentageToDecimal(getEntry().getPaymentType().getTerms().getTax());
			return getEntry().getGrossValue().multiply(tax).setScale(2, RoundingMode.HALF_EVEN);
		}
		return BigDecimal.ZERO;
	}

	public BigDecimal calculateNetValue(BigDecimal addition, BigDecimal discount, BigDecimal tax) {
		return getEntry().getGrossValue()
				.add(coalesce(addition))
				.subtract(coalesce(discount))
				.subtract(coalesce(tax))
				.setScale(2, RoundingMode.HALF_EVEN);
	}

	public BigDecimal calculateNetValue(BigDecimal addition, BigDecimal discount) {
		return calculateNetValue(addition, discount, calculateTaxValue());
	}

	public BigDecimal calculateNetValue() {
		return calculateNetValue(getEntry().getAddition(), getEntry().getDiscount());
	}

	private BigDecimal convertPercentageToDecimal(BigDecimal percentageValue) {
		// Exact: rounding the rate itself would turn 2.5% into 2%
		return coalesce(percentageValue).movePointLeft(2);
	}

	private BigDecimal coalesce(BigDecimal value) {
		return Optional.ofNullable(value).orElse(BigDecimal.ZERO);
	}

	public Entry getEntry() {
		return entry;
	}

}
