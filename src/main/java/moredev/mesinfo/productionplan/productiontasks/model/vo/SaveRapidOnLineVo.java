package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class SaveRapidOnLineVo {

	@Column(name = "PARAMETER")
	@JsonProperty("parameter")
	private String parameter;

	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;

	@Column(name = "TRACK")
	@JsonProperty("track")
	private String track;

	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;

	@Column(name = "DEVICE_STATUS")
	@JsonProperty("deviceStatus")
	private String deviceStatus;

	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private String deviceSeq;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	@Column(name = "PROJECT_SIZE")
	@JsonProperty("projectSize")
	private String projectSize;

	@Column(name = "REPLACE_MO_NUMBER")
	@JsonProperty("replaceMoNumber")
	private String replaceMoNumber;

	@Column(name = "REPLACE_PROJECT_SIZE")
	@JsonProperty("replaceProjectSize")
	private String replaceProjectSize;

	@Column(name = "REPLACE_MODEL_CODEID")
	@JsonProperty("replaceModelCodeId")
	private String replaceModelCodeId;

	@Column(name = "REPLACE_PROJECT_ID")
	@JsonProperty("replaceProjectId")
	private String replaceProjectId;

	@Column(name = "TREATMENT_TYPE")
	@JsonProperty("treatmentType")
	private String treatmentType;

	@Column(name = "REPLACE_REPLACE_CAUSE")
	@JsonProperty("replaceReplaceCause")
	private String replaceReplaceCause;

	@JsonProperty("rapidOnLineVoList")
	private List<RapidOnLineVo> rapidOnLineVoList;
	
	@Column(name = "PROJECT_STEP")
	@JsonProperty("projectStep")
	private String projectStep;

	@JsonProperty("convertMo")
	private String convertMo;

	public String getConvertMo() {
		return convertMo;
	}

	public void setConvertMo(String convertMo) {
		this.convertMo = convertMo;
	}

	public String getParameter() {
		return parameter;
	}

	public void setParameter(String parameter) {
		this.parameter = parameter;
	}

	public String getAreaId() {
		return areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public String getDeviceStatus() {
		return deviceStatus;
	}

	public void setDeviceStatus(String deviceStatus) {
		this.deviceStatus = deviceStatus;
	}

	public String getDeviceSeq() {
		return deviceSeq;
	}

	public void setDeviceSeq(String deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getProjectSize() {
		return projectSize;
	}

	public void setProjectSize(String projectSize) {
		this.projectSize = projectSize;
	}

	public String getReplaceMoNumber() {
		return replaceMoNumber;
	}

	public void setReplaceMoNumber(String replaceMoNumber) {
		this.replaceMoNumber = replaceMoNumber;
	}

	public String getReplaceProjectSize() {
		return replaceProjectSize;
	}

	public void setReplaceProjectSize(String replaceProjectSize) {
		this.replaceProjectSize = replaceProjectSize;
	}

	public String getReplaceModelCodeId() {
		return replaceModelCodeId;
	}

	public void setReplaceModelCodeId(String replaceModelCodeId) {
		this.replaceModelCodeId = replaceModelCodeId;
	}

	public List<RapidOnLineVo> getRapidOnLineVoList() {
		return rapidOnLineVoList;
	}

	public void setRapidOnLineVoList(List<RapidOnLineVo> rapidOnLineVoList) {
		this.rapidOnLineVoList = rapidOnLineVoList;
	}

	public String getTrack() {
		return track;
	}

	public void setTrack(String track) {
		this.track = track;
	}

	public String getReplaceProjectId() {
		return replaceProjectId;
	}

	public void setReplaceProjectId(String replaceProjectId) {
		this.replaceProjectId = replaceProjectId;
	}

	public String getTreatmentType() {
		return treatmentType;
	}

	public void setTreatmentType(String treatmentType) {
		this.treatmentType = treatmentType;
	}

	public String getReplaceReplaceCause() {
		return replaceReplaceCause;
	}

	public void setReplaceReplaceCause(String replaceReplaceCause) {
		this.replaceReplaceCause = replaceReplaceCause;
	}

	public String getProjectStep() {
		return projectStep;
	}

	public void setProjectStep(String projectStep) {
		this.projectStep = projectStep;
	}

}
