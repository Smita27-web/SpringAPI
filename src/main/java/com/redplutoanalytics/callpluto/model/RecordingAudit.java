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
@Table(name = "recording_audit")
public class RecordingAudit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "recording_audit_id")
	private Long id;

	@ManyToOne
	@JoinColumn(name = "recording_id")
	private RecordingDetails recording;

	@ManyToOne
	@JoinColumn(name = "client_llm_config_id")
	private ClientLlmConfig llmConfig;

	@Column(name = "recording_name")
	private String recordingName;

	@Column(name = "api1_tokens")
	private Integer api1Tokens;

	@Column(name = "api2_tokens")
	private Integer api2Tokens;

	@Column(name = "total_tokens")
	private Integer totalTokens;

	@Column(name = "api1_words")
	private Integer api1Words;

	@Column(name = "api2_words")
	private Integer api2Words;

	@Column(name = "total_word_count")
	private Integer totalWordCount;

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

	public ClientLlmConfig getLlmConfig() {
		return llmConfig;
	}

	public void setLlmConfig(ClientLlmConfig llmConfig) {
		this.llmConfig = llmConfig;
	}

	public String getRecordingName() {
		return recordingName;
	}

	public void setRecordingName(String recordingName) {
		this.recordingName = recordingName;
	}

	public Integer getApi1Tokens() {
		return api1Tokens;
	}

	public void setApi1Tokens(Integer api1Tokens) {
		this.api1Tokens = api1Tokens;
	}

	public Integer getApi2Tokens() {
		return api2Tokens;
	}

	public void setApi2Tokens(Integer api2Tokens) {
		this.api2Tokens = api2Tokens;
	}

	public Integer getTotalTokens() {
		return totalTokens;
	}

	public void setTotalTokens(Integer totalTokens) {
		this.totalTokens = totalTokens;
	}

	public Integer getApi1Words() {
		return api1Words;
	}

	public void setApi1Words(Integer api1Words) {
		this.api1Words = api1Words;
	}

	public Integer getApi2Words() {
		return api2Words;
	}

	public void setApi2Words(Integer api2Words) {
		this.api2Words = api2Words;
	}

	public Integer getTotalWordCount() {
		return totalWordCount;
	}

	public void setTotalWordCount(Integer totalWordCount) {
		this.totalWordCount = totalWordCount;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
