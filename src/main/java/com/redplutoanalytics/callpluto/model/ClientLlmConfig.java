package com.redplutoanalytics.callpluto.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "client_llm_config")
public class ClientLlmConfig {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "client_llm_config_id")
	private Long id;

	@Column(name = "redpluto_client_name")
	private String redplutoClientName;

	@Column(name = "llm_model_name")
	private String llmModelName;

	@Column(name = "concurrency_limit")
	private Integer concurrencyLimit;

	@Column(name = "api_key")
	private String apiKey;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	@Column(name = "updated_date")
	private LocalDateTime updatedDate;

	@Column(name = "is_active")
	private String isActive;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRedplutoClientName() {
		return redplutoClientName;
	}

	public void setRedplutoClientName(String redplutoClientName) {
		this.redplutoClientName = redplutoClientName;
	}

	public String getLlmModelName() {
		return llmModelName;
	}

	public void setLlmModelName(String llmModelName) {
		this.llmModelName = llmModelName;
	}

	public Integer getConcurrencyLimit() {
		return concurrencyLimit;
	}

	public void setConcurrencyLimit(Integer concurrencyLimit) {
		this.concurrencyLimit = concurrencyLimit;
	}

	public String getApiKey() {
		return apiKey;
	}

	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
	}

	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}
}
