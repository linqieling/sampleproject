package moredev.productionctrl.packagemanage.productworkreport.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年10月23日 下午5:40:17
 */
public class MoInfoVo {

	@Column(name = "MO_ID")
	@JsonProperty("moId")
	private String moId;

	@Column(name = "MO_ONLINE_ID")
	@JsonProperty("moOnlineId")
	private String moOnlineId;

	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;

	@Column(name = "MODEL_NAME")
	@JsonProperty("modelName")
	private String modelName;

	@Column(name = "MODEL_SPEC")
	@JsonProperty("modelSpec")
	private String modelSpec;

	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;

	public String getModelVer() {
		return modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getMoId() {
		return moId;
	}

	public void setMoId(String moId) {
		this.moId = moId;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelName() {
		return modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getModelSpec() {
		return modelSpec;
	}

	public void setModelSpec(String modelSpec) {
		this.modelSpec = modelSpec;
	}

	public String getMoOnlineId() {
		return moOnlineId;
	}

	public void setMoOnlineId(String moOnlineId) {
		this.moOnlineId = moOnlineId;
	}

}

