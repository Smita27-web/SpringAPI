package com.redplutoanalytics.callpluto.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_details")
public class ProductDetails {

	@Id
	@Column(name = "product_details_id")
	private Integer productDetailsId;

	@Column(name = "product_name")
	private String productName;

	@Column(name = "average_revenue_per_transaction")
	private Float averageRevenuePerTransaction;

	@Column(name = "average_commission")
	private Float averageCommission;

	@Column(name = "created_date")
	private LocalDate createdDate;

	public Integer getProductDetailsId() {
		return productDetailsId;
	}

	public void setProductDetailsId(Integer productDetailsId) {
		this.productDetailsId = productDetailsId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public Float getAverageRevenuePerTransaction() {
		return averageRevenuePerTransaction;
	}

	public void setAverageRevenuePerTransaction(Float averageRevenuePerTransaction) {
		this.averageRevenuePerTransaction = averageRevenuePerTransaction;
	}

	public Float getAverageCommission() {
		return averageCommission;
	}

	public void setAverageCommission(Float averageCommission) {
		this.averageCommission = averageCommission;
	}

	public LocalDate getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}

}
