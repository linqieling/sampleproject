package moredev.baseinfo.configurationcenter.production.workshop.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

/**
 * @Description:
 * @version 1.0
 * @author hqj
 * @date 2022年10月26日 下午7:23:54
 */
@Table("T_CO_AREA")
public class CoAreaVo {
	/**
	 * 主键
	 */
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	 * 线体属性
	 */
	@Column(name = "AREA_ATTR")
	@JsonProperty("areaAttr")
	private String areaAttr;
	/**
	 * 区域名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	 * 区域编码
	 */
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	 * 区域类型
	 */
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	 * 所属工序
	 */
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	 * 是否管控Feeder
	 */
	@Column(name = "IS_FEEDER_CONTROL")
	@JsonProperty("isFeederControl")
	private String isFeederControl;
	/**
	 * 是否停线统计
	 */
	@Column(name = "IS_STOP")
	@JsonProperty("isStop")
	private String isStop;
	/**
	 * 是否双轨
	 */
	@Column(name = "IS_TWO_TRACK")
	@JsonProperty("isTwoTrack")
	private String isTwoTrack;
	/**
	 * 是否有效
	 */
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
	/**
	 * 父级区域编码
	 */
	@Column(name = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;
	/**
	 * 生产阶别
	 */
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	 * 所属工种
	 */
	@Column(name = "ROLE_ID")
	@JsonProperty("roleId")
	private String roleId;
	/**
	 * 停线统计标准
	 */
	@Column(name = "STOP_TIME")
	@JsonProperty("stopTime")
	private BigDecimal stopTime;
	/**
	 * 轨道
	 */
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAreaAttr() {
		return areaAttr;
	}
	public void setAreaAttr(String areaAttr) {
		this.areaAttr = areaAttr;
	}
	public String getAreaName() {
		return areaName;
	}
	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}
	public String getAreaSn() {
		return areaSn;
	}
	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}
	public String getAreaType() {
		return areaType;
	}
	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}
	public String getGroupCode() {
		return groupCode;
	}
	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}
	public String getIsFeederControl() {
		return isFeederControl;
	}
	public void setIsFeederControl(String isFeederControl) {
		this.isFeederControl = isFeederControl;
	}
	public String getIsStop() {
		return isStop;
	}
	public void setIsStop(String isStop) {
		this.isStop = isStop;
	}
	public String getIsTwoTrack() {
		return isTwoTrack;
	}
	public void setIsTwoTrack(String isTwoTrack) {
		this.isTwoTrack = isTwoTrack;
	}
	public String getIsValid() {
		return isValid;
	}
	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}
	public String getParentSn() {
		return parentSn;
	}
	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}
	public String getProductStep() {
		return productStep;
	}
	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}
	public String getRoleId() {
		return roleId;
	}
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
	public BigDecimal getStopTime() {
		return stopTime;
	}
	public void setStopTime(BigDecimal stopTime) {
		this.stopTime = stopTime;
	}
	public String getTrackType() {
		return trackType;
	}
	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}
	
}

