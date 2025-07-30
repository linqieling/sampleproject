package moredev.wmsinfo.msdmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_仓库MSD物料信息模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_WMS_MSD_INFO")
@DataVersion
public class WmsMsdInfo implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 烘烤衰减
	*/
	@Column(name = "BAKE_DECAY")
	@JsonProperty("bakeDecay")
	private BigDecimal bakeDecay;
	/**
	* 烘烤总时长
	*/
	@Column(name = "BAKE_LIMIT")
	@JsonProperty("bakeLimit")
	private BigDecimal bakeLimit;
	/**
	* 烘烤下限
	*/
	@Column(name = "BAKE_LOWER_LIMIT")
	@JsonProperty("bakeLowerLimit")
	private BigDecimal bakeLowerLimit;
	/**
	* 烘烤温度
	*/
	@Column(name = "BAKE_TEMP")
	@JsonProperty("bakeTemp")
	private BigDecimal bakeTemp;
	/**
	* 烘烤开始时间
	*/
	@Column(name = "BAKE_TIME")
	@JsonProperty("bakeTime")
	private Date bakeTime;
	/**
	* 累计烘烤次数
	*/
	@Column(name = "BAKE_TIMES")
	@JsonProperty("bakeTimes")
	private BigDecimal bakeTimes;
	/**
	* 烘烤实际结束时间
	*/
	@Column(name = "BAKE_TIME_END")
	@JsonProperty("bakeTimeEnd")
	private Date bakeTimeEnd;
	/**
	* 烘烤设定时长
	*/
	@Column(name = "BAKE_TIMING")
	@JsonProperty("bakeTiming")
	private BigDecimal bakeTiming;
	/**
	* 累计烘烤时长(H)
	*/
	@Column(name = "BAKE_TOTAL")
	@JsonProperty("bakeTotal")
	private BigDecimal bakeTotal;
	/**
	* 烘烤上限
	*/
	@Column(name = "BAKE_UPPER_LIMIT")
	@JsonProperty("bakeUpperLimit")
	private BigDecimal bakeUpperLimit;
	/**
	* 过期时间
	*/
	@Column(name = "EXPIRE_TIME")
	@JsonProperty("expireTime")
	private Date expireTime;
	/**
	* 暴露开始时间
	*/
	@Column(name = "EXPOSURE_TIME")
	@JsonProperty("exposureTime")
	private Date exposureTime;
	/**
	* 累计暴露时长(H)
	*/
	@Column(name = "EXPOSURE_TOTAL")
	@JsonProperty("exposureTotal")
	private BigDecimal exposureTotal;
	/**
	* 放行标志(YN)
	*/
	@Column(name = "IS_PASS")
	@JsonProperty("isPass")
	private String isPass;
	/**
	* 在库标志(YN)
	*/
	@Column(name = "IS_STORAGE")
	@JsonProperty("isStorage")
	private String isStorage;
	/**
	* 物料料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 物料批次
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_NUM")
	@JsonProperty("itemNum")
	private BigDecimal itemNum;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 温敏等级
	*/
	@Column(name = "MSD_LEVEL")
	@JsonProperty("msdLevel")
	private String msdLevel;
	/**
	* 放行说明
	*/
	@Column(name = "PASS_MEMO")
	@JsonProperty("passMemo")
	private String passMemo;
	/**
	* 入库操作员
	*/
	@Column(name = "RECEIVE_EMP")
	@JsonProperty("receiveEmp")
	private String receiveEmp;
	/**
	* 入库时间
	*/
	@Column(name = "RECEIVE_TIME")
	@JsonProperty("receiveTime")
	private Date receiveTime;
	/**
	* 规则ID
	*/
	@Column(name = "RULE_ID")
	@JsonProperty("ruleId")
	private String ruleId;
	/**
	* 累计单次暴露时长
	*/
	@Column(name = "SINGLE_EXPOSURE_TOTAL")
	@JsonProperty("singleExposureTotal")
	private BigDecimal singleExposureTotal;
	/**
	* 状态 1、拆分，2、密封，3、烘烤，4、干燥，5、报废
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 元件厚度(mm)
	*/
	@Column(name = "THICKNESS")
	@JsonProperty("thickness")
	private BigDecimal thickness;
	/**
	* 累计拆封次数
	*/
	@Column(name = "UNPACK_TIMES")
	@JsonProperty("unpackTimes")
	private BigDecimal unpackTimes;
	/**
	* 作业区域
	*/
	@Column(name = "WORK_AREA")
	@JsonProperty("workArea")
	private String workArea;
	/**
	* 衰减后烘烤总时长(H)
	*/
	@BussVirtualColumn(alias = "BAKE_HOURS")
	@JsonProperty("bakeHours")
	private String bakeHours;
	/**
	* 烘烤状态
	*/
	@BussVirtualColumn(alias = "BAKE_STATUS")
	@JsonProperty("bakeStatus")
	private String bakeStatus;
	/**
	* 预计结束时间
	*/
	@BussVirtualColumn(alias = "OVEN_END")
	@JsonProperty("ovenEnd")
	private Date ovenEnd;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public BigDecimal getBakeDecay() {
		return this.bakeDecay;
	}

	public void setBakeDecay(BigDecimal bakeDecay) {
		this.bakeDecay = bakeDecay;
	}

	public BigDecimal getBakeLimit() {
		return this.bakeLimit;
	}

	public void setBakeLimit(BigDecimal bakeLimit) {
		this.bakeLimit = bakeLimit;
	}

	public BigDecimal getBakeLowerLimit() {
		return this.bakeLowerLimit;
	}

	public void setBakeLowerLimit(BigDecimal bakeLowerLimit) {
		this.bakeLowerLimit = bakeLowerLimit;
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

	public BigDecimal getBakeTimes() {
		return this.bakeTimes;
	}

	public void setBakeTimes(BigDecimal bakeTimes) {
		this.bakeTimes = bakeTimes;
	}

	public Date getBakeTimeEnd() {
		return this.bakeTimeEnd;
	}

	public void setBakeTimeEnd(Date bakeTimeEnd) {
		this.bakeTimeEnd = bakeTimeEnd;
	}

	public BigDecimal getBakeTiming() {
		return this.bakeTiming;
	}

	public void setBakeTiming(BigDecimal bakeTiming) {
		this.bakeTiming = bakeTiming;
	}

	public BigDecimal getBakeTotal() {
		return this.bakeTotal;
	}

	public void setBakeTotal(BigDecimal bakeTotal) {
		this.bakeTotal = bakeTotal;
	}

	public BigDecimal getBakeUpperLimit() {
		return this.bakeUpperLimit;
	}

	public void setBakeUpperLimit(BigDecimal bakeUpperLimit) {
		this.bakeUpperLimit = bakeUpperLimit;
	}

	public Date getExpireTime() {
		return this.expireTime;
	}

	public void setExpireTime(Date expireTime) {
		this.expireTime = expireTime;
	}

	public Date getExposureTime() {
		return this.exposureTime;
	}

	public void setExposureTime(Date exposureTime) {
		this.exposureTime = exposureTime;
	}

	public BigDecimal getExposureTotal() {
		return this.exposureTotal;
	}

	public void setExposureTotal(BigDecimal exposureTotal) {
		this.exposureTotal = exposureTotal;
	}

	public String getIsPass() {
		return this.isPass;
	}

	public void setIsPass(String isPass) {
		this.isPass = isPass;
	}

	public String getIsStorage() {
		return this.isStorage;
	}

	public void setIsStorage(String isStorage) {
		this.isStorage = isStorage;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public BigDecimal getItemNum() {
		return this.itemNum;
	}

	public void setItemNum(BigDecimal itemNum) {
		this.itemNum = itemNum;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getMsdLevel() {
		return this.msdLevel;
	}

	public void setMsdLevel(String msdLevel) {
		this.msdLevel = msdLevel;
	}

	public String getPassMemo() {
		return this.passMemo;
	}

	public void setPassMemo(String passMemo) {
		this.passMemo = passMemo;
	}

	public String getReceiveEmp() {
		return this.receiveEmp;
	}

	public void setReceiveEmp(String receiveEmp) {
		this.receiveEmp = receiveEmp;
	}

	public Date getReceiveTime() {
		return this.receiveTime;
	}

	public void setReceiveTime(Date receiveTime) {
		this.receiveTime = receiveTime;
	}

	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public BigDecimal getSingleExposureTotal() {
		return this.singleExposureTotal;
	}

	public void setSingleExposureTotal(BigDecimal singleExposureTotal) {
		this.singleExposureTotal = singleExposureTotal;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getThickness() {
		return this.thickness;
	}

	public void setThickness(BigDecimal thickness) {
		this.thickness = thickness;
	}

	public BigDecimal getUnpackTimes() {
		return this.unpackTimes;
	}

	public void setUnpackTimes(BigDecimal unpackTimes) {
		this.unpackTimes = unpackTimes;
	}

	public String getWorkArea() {
		return this.workArea;
	}

	public void setWorkArea(String workArea) {
		this.workArea = workArea;
	}

	public String getBakeHours() {
		return this.bakeHours;
	}

	public void setBakeHours(String bakeHours) {
		this.bakeHours = bakeHours;
	}

	public String getBakeStatus() {
		return this.bakeStatus;
	}

	public void setBakeStatus(String bakeStatus) {
		this.bakeStatus = bakeStatus;
	}

	public Date getOvenEnd() {
		return this.ovenEnd;
	}

	public void setOvenEnd(Date ovenEnd) {
		this.ovenEnd = ovenEnd;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}