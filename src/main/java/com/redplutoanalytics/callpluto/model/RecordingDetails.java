package com.redplutoanalytics.callpluto.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "recording_details")
public class RecordingDetails {

	@Id
	@Column(name = "recording_id")
	private Integer recordingId;

	@ManyToOne
	@JoinColumn(name = "batch_id")
	private RecordingBatch batch;

	@ManyToOne
	@JoinColumn(name = "client_key")
	private ClientDetails client;

	@ManyToOne
	@JoinColumn(name = "rm_id")
	private EmployeeDetails employee;

	@Column(name = "recording_name")
	private String recordingName;

	@Column(name = "recording_processed_flag")
	private String recordingProcessedFlag;

	@Column(name = "call_type")
	private String callType;

	@Column(name = "start_time")
	private LocalDateTime startTime;

	@Column(name = "end_time")
	private LocalDateTime endTime;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Integer getRecordingId() {
		return recordingId;
	}

	public void setRecordingId(Integer recordingId) {
		this.recordingId = recordingId;
	}

	public RecordingBatch getBatch() {
		return batch;
	}

	public void setBatch(RecordingBatch batch) {
		this.batch = batch;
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

	public String getRecordingName() {
		return recordingName;
	}

	public void setRecordingName(String recordingName) {
		this.recordingName = recordingName;
	}

	public String getRecordingProcessedFlag() {
		return recordingProcessedFlag;
	}

	public void setRecordingProcessedFlag(String recordingProcessedFlag) {
		this.recordingProcessedFlag = recordingProcessedFlag;
	}

	public String getCallType() {
		return callType;
	}

	public void setCallType(String callType) {
		this.callType = callType;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
