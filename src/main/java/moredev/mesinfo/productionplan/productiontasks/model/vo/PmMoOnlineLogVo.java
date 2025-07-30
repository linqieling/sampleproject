package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnlineLog;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年2月9日 上午10:56:48
 */
public class PmMoOnlineLogVo extends PmMoOnlineLog {

	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@Column(name = "MODEL_NAME")
	@JsonProperty("modelName")
	private String modelName;

	@Column(name = "MODEL_SPEC")
	@JsonProperty("modelSpec")
	private String modelSpec;

	@Column(name = "ONLINE_EMP_NAME")
	@JsonProperty("onlineEmpName")
	private String onlineEmpName;

	@Column(name = "ONLINE_TIME_STR")
	@JsonProperty("onlineTimeStr")
	private String onlineTimeStr;

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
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

	public String getOnlineEmpName() {
		return onlineEmpName;
	}

	public void setOnlineEmpName(String onlineEmpName) {
		this.onlineEmpName = onlineEmpName;
	}

	public String getOnlineTimeStr() {
		return onlineTimeStr;
	}

	public void setOnlineTimeStr(String onlineTimeStr) {
		this.onlineTimeStr = onlineTimeStr;
	}



}

