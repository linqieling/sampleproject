package moredev.baseinfo.configurationcenter.production.workshop.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年10月26日 下午7:35:03
 */
@Table("T_CO_AREA_CHARGE")
public class CoAreaChargeVo {
	/**
	 * 主键
	 */
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	 * 区域ID
	 */
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	 * 设备负责人
	 */
	@Column(name = "DEVICE_EMP")
	@JsonProperty("deviceEmp")
	private String deviceEmp;
	/**
	 * 主负责人
	 */
	@Column(name = "MAIN_EMP")
	@JsonProperty("mainEmp")
	private String mainEmp;
	/**
	 * 品质负责人
	 */
	@Column(name = "QM_EMP")
	@JsonProperty("qmEmp")
	private String qmEmp;
	/**
	 * 工艺负责人
	 */
	@Column(name = "TECH_EMP")
	@JsonProperty("techEmp")
	private String techEmp;
	/**
	 * 班别
	 */
	@Column(name = "WORK_CLASS")
	@JsonProperty("workClass")
	private String workClass;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAreaId() {
		return areaId;
	}
	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}
	public String getDeviceEmp() {
		return deviceEmp;
	}
	public void setDeviceEmp(String deviceEmp) {
		this.deviceEmp = deviceEmp;
	}
	public String getMainEmp() {
		return mainEmp;
	}
	public void setMainEmp(String mainEmp) {
		this.mainEmp = mainEmp;
	}
	public String getQmEmp() {
		return qmEmp;
	}
	public void setQmEmp(String qmEmp) {
		this.qmEmp = qmEmp;
	}
	public String getTechEmp() {
		return techEmp;
	}
	public void setTechEmp(String techEmp) {
		this.techEmp = techEmp;
	}
	public String getWorkClass() {
		return workClass;
	}
	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}
	
	
}

