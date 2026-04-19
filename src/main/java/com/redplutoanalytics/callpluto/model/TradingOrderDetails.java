package com.redplutoanalytics.callpluto.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "trading_order_details")
public class TradingOrderDetails {

	@Id
	@Column(name = "trading_order_details_id")
	private Integer tradingOrderDetailsId;

	@ManyToOne
	@JoinColumn(name = "client_key")
	private ClientDetails client;

	@ManyToOne
	@JoinColumn(name = "rm_id")
	private EmployeeDetails employee;

	@ManyToOne
	@JoinColumn(name = "instrument_id")
	private EquityDetails equity;

	@ManyToOne
	@JoinColumn(name = "product_details_id")
	private ProductDetails product;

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

	@Column(name = "order_execution_time")
	private LocalDateTime orderExecutionTime;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Integer getTradingOrderDetailsId() {
		return tradingOrderDetailsId;
	}

	public void setTradingOrderDetailsId(Integer tradingOrderDetailsId) {
		this.tradingOrderDetailsId = tradingOrderDetailsId;
	}

	public ClientDetails getClient() {
		return client;
	}

	public void setClient(ClientDetails client) {
		this.client = client;
	}

	public EmployeeDetails getEmployee() {
		return employee;
	}

	public void setEmployee(EmployeeDetails employee) {
		this.employee = employee;
	}

	public EquityDetails getEquity() {
		return equity;
	}

	public void setEquity(EquityDetails equity) {
		this.equity = equity;
	}

	public ProductDetails getProduct() {
		return product;
	}

	public void setProduct(ProductDetails product) {
		this.product = product;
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

	public LocalDateTime getOrderExecutionTime() {
		return orderExecutionTime;
	}

	public void setOrderExecutionTime(LocalDateTime orderExecutionTime) {
		this.orderExecutionTime = orderExecutionTime;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
