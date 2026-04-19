package com.redplutoanalytics.callpluto.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "equity_details")
public class EquityDetails {

	@Id
	@Column(name = "instrument_id")
	private Integer instrumentId;

	@ManyToOne
	@JoinColumn(name = "product_details_id")
	private ProductDetails product;

	@Column(name = "instrument_name")
	private String instrumentName;

	@Column(name = "nse_code")
	private String nseCode;

	@Column(name = "bse_code")
	private Integer bseCode;

	@Column
	private String isin;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Integer getInstrumentId() {
		return instrumentId;
	}

	public void setInstrumentId(Integer instrumentId) {
		this.instrumentId = instrumentId;
	}

	public ProductDetails getProduct() {
		return product;
	}

	public void setProduct(ProductDetails product) {
		this.product = product;
	}

	public String getInstrumentName() {
		return instrumentName;
	}

	public void setInstrumentName(String instrumentName) {
		this.instrumentName = instrumentName;
	}

	public String getNseCode() {
		return nseCode;
	}

	public void setNseCode(String nseCode) {
		this.nseCode = nseCode;
	}

	public Integer getBseCode() {
		return bseCode;
	}

	public void setBseCode(Integer bseCode) {
		this.bseCode = bseCode;
	}

	public String getIsin() {
		return isin;
	}

	public void setIsin(String isin) {
		this.isin = isin;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
