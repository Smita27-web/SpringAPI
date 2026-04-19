package com.redplutoanalytics.callpluto.model;

import java.time.Duration;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "qa_validation_output")
public class QaValidationOutput {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "qa_validation_output_id")
	private Long id;

	@ManyToOne
	@JoinColumn(name = "trading_order_details_id")
	private TradingOrderDetails tradingOrder;

	@ManyToOne
	@JoinColumn(name = "call_order_details_id")
	private CallOrderDetails callOrder;

	@Column(name = "rm_name")
	private String rmName;

	@Column(name = "client_name")
	private String clientName;

	@Column(name = "instrument_name")
	private String instrumentName;

	@Column(name = "call_type_from_recording")
	private String callTypeFromRecording;

	@Column(name = "call_type_from_trading_order")
	private String callTypeFromTradingOrder;

	@Column(name = "transaction_type_from_recording")
	private String transactionTypeFromRecording;

	@Column(name = "transaction_type_from_trading_order")
	private String transactionTypeFromTradingOrder;

	@Column(name = "call_order_quantity")
	private String callOrderQuantity;

	@Column(name = "trading_order_quantity")
	private String tradingOrderQuantity;

	@Column(name = "call_order_price")
	private Float callOrderPrice;

	@Column(name = "trading_order_price")
	private Float tradingOrderPrice;

	@Column(name = "order_placed_time")
	private LocalDateTime orderPlacedTime;

	@Column(name = "order_execution_time")
	private LocalDateTime orderExecutionTime;

	@Column(name = "qty_difference")
	private Long qtyDifference;

	@Column(name = "qty_threshold")
	private Float qtyThreshold;

	@Column(name = "qty_qa_status")
	private String qtyQaStatus;

	@ManyToOne
	@JoinColumn(name = "qty_mismatch_reason_id")
	private MismatchReasons qtyMismatchReason;

	@Column(name = "price_difference")
	private Float priceDifference;

	@Column(name = "price_threshold")
	private Float priceThreshold;

	@Column(name = "price_qa_status")
	private String priceQaStatus;

	@ManyToOne
	@JoinColumn(name = "price_mismatch_reason_id")
	private MismatchReasons priceMismatchReason;

	@Column(name = "time_difference")
	private Duration timeDifference;

	@Column(name = "time_threshold")
	private Integer timeThreshold;

	@Column(name = "time_qa_status")
	private String timeQaStatus;

	@ManyToOne
	@JoinColumn(name = "time_mismatch_reason_id")
	private MismatchReasons timeMismatchReason;

	@Column(name = "final_qa_status")
	private String finalQaStatus;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public TradingOrderDetails getTradingOrder() {
		return tradingOrder;
	}

	public void setTradingOrder(TradingOrderDetails tradingOrder) {
		this.tradingOrder = tradingOrder;
	}

	public CallOrderDetails getCallOrder() {
		return callOrder;
	}

	public void setCallOrder(CallOrderDetails callOrder) {
		this.callOrder = callOrder;
	}

	public String getRmName() {
		return rmName;
	}

	public void setRmName(String rmName) {
		this.rmName = rmName;
	}

	public String getClientName() {
		return clientName;
	}

	public void setClientName(String clientName) {
		this.clientName = clientName;
	}

	public String getInstrumentName() {
		return instrumentName;
	}

	public void setInstrumentName(String instrumentName) {
		this.instrumentName = instrumentName;
	}

	public String getCallTypeFromRecording() {
		return callTypeFromRecording;
	}

	public void setCallTypeFromRecording(String callTypeFromRecording) {
		this.callTypeFromRecording = callTypeFromRecording;
	}

	public String getCallTypeFromTradingOrder() {
		return callTypeFromTradingOrder;
	}

	public void setCallTypeFromTradingOrder(String callTypeFromTradingOrder) {
		this.callTypeFromTradingOrder = callTypeFromTradingOrder;
	}

	public String getTransactionTypeFromRecording() {
		return transactionTypeFromRecording;
	}

	public void setTransactionTypeFromRecording(String transactionTypeFromRecording) {
		this.transactionTypeFromRecording = transactionTypeFromRecording;
	}

	public String getTransactionTypeFromTradingOrder() {
		return transactionTypeFromTradingOrder;
	}

	public void setTransactionTypeFromTradingOrder(String transactionTypeFromTradingOrder) {
		this.transactionTypeFromTradingOrder = transactionTypeFromTradingOrder;
	}

	public String getCallOrderQuantity() {
		return callOrderQuantity;
	}

	public void setCallOrderQuantity(String callOrderQuantity) {
		this.callOrderQuantity = callOrderQuantity;
	}

	public String getTradingOrderQuantity() {
		return tradingOrderQuantity;
	}

	public void setTradingOrderQuantity(String tradingOrderQuantity) {
		this.tradingOrderQuantity = tradingOrderQuantity;
	}

	public Float getCallOrderPrice() {
		return callOrderPrice;
	}

	public void setCallOrderPrice(Float callOrderPrice) {
		this.callOrderPrice = callOrderPrice;
	}

	public Float getTradingOrderPrice() {
		return tradingOrderPrice;
	}

	public void setTradingOrderPrice(Float tradingOrderPrice) {
		this.tradingOrderPrice = tradingOrderPrice;
	}

	public LocalDateTime getOrderPlacedTime() {
		return orderPlacedTime;
	}

	public void setOrderPlacedTime(LocalDateTime orderPlacedTime) {
		this.orderPlacedTime = orderPlacedTime;
	}

	public LocalDateTime getOrderExecutionTime() {
		return orderExecutionTime;
	}

	public void setOrderExecutionTime(LocalDateTime orderExecutionTime) {
		this.orderExecutionTime = orderExecutionTime;
	}

	public Long getQtyDifference() {
		return qtyDifference;
	}

	public void setQtyDifference(Long qtyDifference) {
		this.qtyDifference = qtyDifference;
	}

	public Float getQtyThreshold() {
		return qtyThreshold;
	}

	public void setQtyThreshold(Float qtyThreshold) {
		this.qtyThreshold = qtyThreshold;
	}

	public String getQtyQaStatus() {
		return qtyQaStatus;
	}

	public void setQtyQaStatus(String qtyQaStatus) {
		this.qtyQaStatus = qtyQaStatus;
	}

	public MismatchReasons getQtyMismatchReason() {
		return qtyMismatchReason;
	}

	public void setQtyMismatchReason(MismatchReasons qtyMismatchReason) {
		this.qtyMismatchReason = qtyMismatchReason;
	}

	public Float getPriceDifference() {
		return priceDifference;
	}

	public void setPriceDifference(Float priceDifference) {
		this.priceDifference = priceDifference;
	}

	public Float getPriceThreshold() {
		return priceThreshold;
	}

	public void setPriceThreshold(Float priceThreshold) {
		this.priceThreshold = priceThreshold;
	}

	public String getPriceQaStatus() {
		return priceQaStatus;
	}

	public void setPriceQaStatus(String priceQaStatus) {
		this.priceQaStatus = priceQaStatus;
	}

	public MismatchReasons getPriceMismatchReason() {
		return priceMismatchReason;
	}

	public void setPriceMismatchReason(MismatchReasons priceMismatchReason) {
		this.priceMismatchReason = priceMismatchReason;
	}

	public Duration getTimeDifference() {
		return timeDifference;
	}

	public void setTimeDifference(Duration timeDifference) {
		this.timeDifference = timeDifference;
	}

	public Integer getTimeThreshold() {
		return timeThreshold;
	}

	public void setTimeThreshold(Integer timeThreshold) {
		this.timeThreshold = timeThreshold;
	}

	public String getTimeQaStatus() {
		return timeQaStatus;
	}

	public void setTimeQaStatus(String timeQaStatus) {
		this.timeQaStatus = timeQaStatus;
	}

	public MismatchReasons getTimeMismatchReason() {
		return timeMismatchReason;
	}

	public void setTimeMismatchReason(MismatchReasons timeMismatchReason) {
		this.timeMismatchReason = timeMismatchReason;
	}

	public String getFinalQaStatus() {
		return finalQaStatus;
	}

	public void setFinalQaStatus(String finalQaStatus) {
		this.finalQaStatus = finalQaStatus;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
