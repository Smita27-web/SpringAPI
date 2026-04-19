package com.redplutoanalytics.callpluto.model;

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
@Table(name = "miss_business_opportunity")
public class MissBusinessOpportunity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "miss_buss_opp_id")
	private Long id;

	@ManyToOne
	@JoinColumn(name = "recording_id")
	private RecordingDetails recording;

	@Column(name = "miss_buss_opp_status")
	private String status;

	@Column(name = "miss_buss_opp_summary", columnDefinition = "TEXT")
	private String summary;

	@Column(name = "miss_buss_opp_category")
	private String category;

	@Column(name = "product_name")
	private String productName;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public RecordingDetails getRecording() {
		return recording;
	}

	public void setRecording(RecordingDetails recording) {
		this.recording = recording;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
