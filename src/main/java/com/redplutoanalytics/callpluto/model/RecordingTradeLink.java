package com.redplutoanalytics.callpluto.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "recording_trade_link")
public class RecordingTradeLink {

	@Id
	@Column(name = "recording_trade_link_id")
	private Integer recordingTradeLinkId;

	@ManyToOne
	@JoinColumn(name = "recording_id")
	private RecordingDetails recording;

	@ManyToOne
	@JoinColumn(name = "trading_order_details_id")
	private TradingOrderDetails tradingOrder;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	public Integer getRecordingTradeLinkId() {
		return recordingTradeLinkId;
	}

	public void setRecordingTradeLinkId(Integer recordingTradeLinkId) {
		this.recordingTradeLinkId = recordingTradeLinkId;
	}

	public RecordingDetails getRecording() {
		return recording;
	}

	public void setRecording(RecordingDetails recording) {
		this.recording = recording;
	}

	public TradingOrderDetails getTradingOrder() {
		return tradingOrder;
	}

	public void setTradingOrder(TradingOrderDetails tradingOrder) {
		this.tradingOrder = tradingOrder;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
}
