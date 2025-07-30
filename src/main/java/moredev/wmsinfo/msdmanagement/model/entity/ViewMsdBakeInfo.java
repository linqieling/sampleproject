package moredev.wmsinfo.msdmanagement.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：MSD烘烤信息模型
* @author zy
* 2023-11-06
*/
@BussVirtualTable
@DataVersion
public class ViewMsdBakeInfo   {

	/**
	* MSD信息表主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建用户ID
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改用户ID
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 入库时间
	*/
	@BussVirtualColumn(alias = "RECEIVE_TIME")
	@JsonProperty("receiveTime")
	private Date receiveTime;
	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 烘烤状态
	*/
	@BussVirtualColumn(alias = "BAKE_STATUS")
	@JsonProperty("bakeStatus")
	private String bakeStatus;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_NUM")
	@JsonProperty("itemNum")
	private BigDecimal itemNum;
	/**
	* 物料批次
	*/
	@BussVirtualColumn(alias = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 管控规则
	*/
	@BussVirtualColumn(alias = "RULE_NAME")
	@JsonProperty("ruleName")
	private String ruleName;
	/**
	* 烘箱
	*/
	@BussVirtualColumn(alias = "OVEN_SN")
	@JsonProperty("ovenSn")
	private String ovenSn;
	/**
	* 烘烤温度
	*/
	@BussVirtualColumn(alias = "BAKE_TEMP")
	@JsonProperty("bakeTemp")
	private BigDecimal bakeTemp;
	/**
	* 烘烤开始时间
	*/
	@BussVirtualColumn(alias = "BAKE_TIME")
	@JsonProperty("bakeTime")
	private Date bakeTime;
	/**
	* 预计结束时间
	*/
	@BussVirtualColumn(alias = "OVEN_END")
	@JsonProperty("ovenEnd")
	private Date ovenEnd;
	/**
	* 本次已烘烤时长(H)
	*/
	@BussVirtualColumn(alias = "BAKE_HOURS")
	@JsonProperty("bakeHours")
	private BigDecimal bakeHours;
	/**
	* 累计烘烤次数
	*/
	@BussVirtualColumn(alias = "BAKE_TIMES")
	@JsonProperty("bakeTimes")
	private BigDecimal bakeTimes;
	/**
	* 累计烘烤时长(H)
	*/
	@BussVirtualColumn(alias = "BAKE_TOTAL")
	@JsonProperty("bakeTotal")
	private BigDecimal bakeTotal;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public Date getReceiveTime() {
		return this.receiveTime;
	}

	public void setReceiveTime(Date receiveTime) {
		this.receiveTime = receiveTime;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getBakeStatus() {
		return this.bakeStatus;
	}

	public void setBakeStatus(String bakeStatus) {
		this.bakeStatus = bakeStatus;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public BigDecimal getItemNum() {
		return this.itemNum;
	}

	public void setItemNum(BigDecimal itemNum) {
		this.itemNum = itemNum;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getRuleName() {
		return this.ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public String getOvenSn() {
		return this.ovenSn;
	}

	public void setOvenSn(String ovenSn) {
		this.ovenSn = ovenSn;
	}

	public BigDecimal getBakeTemp() {
		return this.bakeTemp;
	}

	public void setBakeTemp(BigDecimal bakeTemp) {
		this.bakeTemp = bakeTemp;
	}

	public Date getBakeTime() {
		return this.bakeTime;
	}

	public void setBakeTime(Date bakeTime) {
		this.bakeTime = bakeTime;
	}

	public Date getOvenEnd() {
		return this.ovenEnd;
	}

	public void setOvenEnd(Date ovenEnd) {
		this.ovenEnd = ovenEnd;
	}

	public BigDecimal getBakeHours() {
		return this.bakeHours;
	}

	public void setBakeHours(BigDecimal bakeHours) {
		this.bakeHours = bakeHours;
	}

	public BigDecimal getBakeTimes() {
		return this.bakeTimes;
	}

	public void setBakeTimes(BigDecimal bakeTimes) {
		this.bakeTimes = bakeTimes;
	}

	public BigDecimal getBakeTotal() {
		return this.bakeTotal;
	}

	public void setBakeTotal(BigDecimal bakeTotal) {
		this.bakeTotal = bakeTotal;
	}


}