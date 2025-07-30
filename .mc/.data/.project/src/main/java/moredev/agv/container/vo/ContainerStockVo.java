package moredev.agv.container.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * 
 * @Title 容器库位VO 
 * @description 容器库位VO
 * @ClassName ContainerStockVo.java
 * @author mkc
 * @version 1.0 developer 2023年6月7日 下午2:18:49 created
 * @see ContainerStockVo.java
 * @since 2023年6月7日 下午2:18:49
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class ContainerStockVo{
	/**
	 * 库位ID
	 */
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;
	/**
	 * 库位状态
	 */
	@Column(name = "status")
	@JsonProperty("status")
	private String status;
	/**
	 * 是否是AGV库位
	 */
	@Column(name = "IS_AGV")
	@JsonProperty("isAgv")
	private String isAgv;
	/**
	 * 是否是AGV操作点
	 */
	@Column(name = "IS_AGV_OPERATE")
	@JsonProperty("isAgvOperate")
	private String isAgvOperate;
	/**
	 * 楼层
	 */
	@Column(name = "FLOOR")
	@JsonProperty("floor")
	private String floor;
	/**
	 * 配送库位ID
	 */
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	 * 配送库位名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	 *库位类型(ABFZ)
	 */
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getIsAgv() {
		return isAgv;
	}
	public void setIsAgv(String isAgv) {
		this.isAgv = isAgv;
	}
	public String getIsAgvOperate() {
		return isAgvOperate;
	}
	public void setIsAgvOperate(String isAgvOperate) {
		this.isAgvOperate = isAgvOperate;
	}
	public String getFloor() {
		return floor;
	}
	public void setFloor(String floor) {
		this.floor = floor;
	}
	public String getAreaId() {
		return areaId;
	}
	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}
	public String getAreaName() {
		return areaName;
	}
	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}
	public String getAreaType() {
		return areaType;
	}
	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}
	
}
