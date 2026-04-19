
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
@Table(name = "recording_lvl_ai_output")
public class RecordingLvlAiOutput {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "recording_lvl_ai_output_id")
	private Long id;

	@ManyToOne
	@JoinColumn(name = "recording_id")
	private RecordingDetails recording;

	@ManyToOne
	@JoinColumn(name = "client_key")
	private ClientDetails client;

	@ManyToOne
	@JoinColumn(name = "rm_id")
	private EmployeeDetails employee;

	@Column(name = "csat_score")
	private Integer csatScore;

	@Column(name = "agent_performance_score")
	private Integer agentPerformanceScore;

	@Column(name = "positive_word_by_agent")
	private String positiveWordByAgent;

	@Column(name = "negative_word_by_agent")
	private String negativeWordByAgent;

	@Column(name = "positive_word_by_client")
	private String positiveWordByClient;

	@Column(name = "negative_word_by_client")
	private String negativeWordByClient;

	@Column(name = "call_transcribe", columnDefinition = "TEXT")
	private String callTranscribe;

	@Column(name = "call_translation", columnDefinition = "TEXT")
	private String callTranslation;

	@Column(name = "call_summary", columnDefinition = "TEXT")
	private String callSummary;

	@Column(name = "call_action_item", columnDefinition = "TEXT")
	private String callActionItem;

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

	public Integer getCsatScore() {
		return csatScore;
	}

	public void setCsatScore(Integer csatScore) {
		this.csatScore = csatScore;
	}

	public Integer getAgentPerformanceScore() {
		return agentPerformanceScore;
	}

	public void setAgentPerformanceScore(Integer agentPerformanceScore) {
		this.agentPerformanceScore = agentPerformanceScore;
	}

	public String getPositiveWordByAgent() {
		return positiveWordByAgent;
	}

	public void setPositiveWordByAgent(String positiveWordByAgent) {
		this.positiveWordByAgent = positiveWordByAgent;
	}

	public String getNegativeWordByAgent() {
		return negativeWordByAgent;
	}

	public void setNegativeWordByAgent(String negativeWordByAgent) {
		this.negativeWordByAgent = negativeWordByAgent;
	}

	public String getPositiveWordByClient() {
		return positiveWordByClient;
	}

	public void setPositiveWordByClient(String positiveWordByClient) {
		this.positiveWordByClient = positiveWordByClient;
	}

	public String getNegativeWordByClient() {
		return negativeWordByClient;
	}

	public void setNegativeWordByClient(String negativeWordByClient) {
		this.negativeWordByClient = negativeWordByClient;
	}

	public String getCallTranscribe() {
		return callTranscribe;
	}

	public void setCallTranscribe(String callTranscribe) {
		this.callTranscribe = callTranscribe;
	}

	public String getCallTranslation() {
		return callTranslation;
	}

	public void setCallTranslation(String callTranslation) {
		this.callTranslation = callTranslation;
	}

	public String getCallSummary() {
		return callSummary;
	}

	public void setCallSummary(String callSummary) {
		this.callSummary = callSummary;
	}

	public String getCallActionItem() {
		return callActionItem;
	}

	public void setCallActionItem(String callActionItem) {
		this.callActionItem = callActionItem;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
