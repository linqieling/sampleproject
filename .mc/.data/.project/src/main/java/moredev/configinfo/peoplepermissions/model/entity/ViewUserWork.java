package moredev.configinfo.peoplepermissions.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：用户工作中心权限虚拟表模型
 * @author gyh
 * 2024-03-04
 */
@BussVirtualTable
@DataVersion
public class ViewUserWork {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 用户ID
	*/
	@BussVirtualColumn(alias = "USER_ID")
	@JsonProperty("userId")
	private String userId;
	/**
	* 工作中心是否启用
	*/
	@BussVirtualColumn(alias = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
	/**
	* 工作中心ID
	*/
	@BussVirtualColumn(alias = "WORK_STATION_ID")
	@JsonProperty("workStationId")
	private String workStationId;
	/**
	* 父级车间信息是否启用
	*/
	@BussVirtualColumn(alias = "PARENT_VALID")
	@JsonProperty("parentValid")
	private String parentValid;
	/**
	* 工作中心SN
	*/
	@BussVirtualColumn(alias = "WORK_STATION_SN")
	@JsonProperty("workStationSn")
	private String workStationSn;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "WORK_STATION_NAME")
	@JsonProperty("workStationName")
	private String workStationName;
	/**
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 线体ID
	*/
	@BussVirtualColumn(alias = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 线体编码
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 线体名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 工序ID
	*/
	@BussVirtualColumn(alias = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 工序名称
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 工序类型
	*/
	@BussVirtualColumn(alias = "GROUP_TYPE")
	@JsonProperty("groupType")
	private String groupType;
	/**
	* 工序过站数
	*/
	@BussVirtualColumn(alias = "OK_QTY")
	@JsonProperty("okQty")
	private BigDecimal okQty;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getWorkStationId() {
		return this.workStationId;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public String getParentValid() {
		return this.parentValid;
	}

	public void setParentValid(String parentValid) {
		this.parentValid = parentValid;
	}

	public String getWorkStationSn() {
		return this.workStationSn;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public String getWorkStationName() {
		return this.workStationName;
	}

	public void setWorkStationName(String workStationName) {
		this.workStationName = workStationName;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupType() {
		return this.groupType;
	}

	public void setGroupType(String groupType) {
		this.groupType = groupType;
	}

	public BigDecimal getOkQty() {
		return this.okQty;
	}

	public void setOkQty(BigDecimal okQty) {
		this.okQty = okQty;
	}


}