package com.more.mes.base.qm.mrb.info.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:52:24
 * @description
 */
public class QmMrbInfoVo {

	@Column(name = "ALARM_TYPE")
	@JsonProperty("alarmType")
	private String alarmType;

	@Column(name = "QM_DOC_NO")
	@JsonProperty("qmDocNo")
	private String qmDocNo;
	
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	
	@Column(name = "TEST_END_TIME")
	@JsonProperty("testEndTime")
	private String testEndTime;

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getAlarmType() {
		return alarmType;
	}

	public void setAlarmType(String alarmType) {
		this.alarmType = alarmType;
	}

	public String getQmDocNo() {
		return qmDocNo;
	}

	public void setQmDocNo(String qmDocNo) {
		this.qmDocNo = qmDocNo;
	}

	public String getTestStep() {
		return testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}


	public String getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getTestEndTime() {
		return testEndTime;
	}

	public void setTestEndTime(String testEndTime) {
		this.testEndTime = testEndTime;
	}
	
	
}
