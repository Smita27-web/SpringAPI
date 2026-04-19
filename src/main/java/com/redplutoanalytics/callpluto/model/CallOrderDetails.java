package com.redplutoanalytics.callpluto.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "call_order_details")
public class CallOrderDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "call_order_details_id")
	private Long id;

	@Column(name = "recording_name")
	private String recordingName;

	@Column(name = "extracted_instrument_name")
	private String extractedInstrumentName;

	@Column
	private Float quantity;

	@Column
	private Float price;

	@Column(name = "transaction_type")
	private String transactionType;

	@Column(name = "stop_loss")
	private Float stopLoss;

	@Column(name = "target_price")
	private Float targetPrice;

	@Column(name = "order_status")
	private String orderStatus;

	@Column(name = "order_placed_time")
	private LocalDateTime orderPlacedTime;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRecordingName() {
		return recordingName;
	}

	public void setRecordingName(String recordingName) {
		this.recordingName = recordingName;
	}

	public String getExtractedInstrumentName() {
		return extractedInstrumentName;
	}

	public void setExtractedInstrumentName(String extractedInstrumentName) {
		this.extractedInstrumentName = extractedInstrumentName;
	}

	public Float getQuantity() {
		return quantity;
	}

	public void setQuantity(Float quantity) {
		this.quantity = quantity;
	}

	public Float getPrice() {
		return price;
	}

	public void setPrice(Float price) {
		this.price = price;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public Float getStopLoss() {
		return stopLoss;
	}

	public void setStopLoss(Float stopLoss) {
		this.stopLoss = stopLoss;
	}

	public Float getTargetPrice() {
		return targetPrice;
	}

	public void setTargetPrice(Float targetPrice) {
		this.targetPrice = targetPrice;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public LocalDateTime getOrderPlacedTime() {
		return orderPlacedTime;
	}

	public void setOrderPlacedTime(LocalDateTime orderPlacedTime) {
		this.orderPlacedTime = orderPlacedTime;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
