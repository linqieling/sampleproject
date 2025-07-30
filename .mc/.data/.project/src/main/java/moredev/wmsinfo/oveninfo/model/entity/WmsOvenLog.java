package moredev.wmsinfo.oveninfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_烤箱使用日志模型
 * @author yjh
 * 2024-02-25
 */
@Table("T_WMS_OVEN_LOG")
@DataVersion
public class WmsOvenLog implements BaseDomain {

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
	* 是否占用(YN)
	*/
	@Column(name = "IS_OCCUPY")
	@JsonProperty("isOccupy")
	private String isOccupy;
	/**
	* 作业时间
	*/
	@Column(name = "OPERATE_TIME")
	@JsonProperty("operateTime")
	private Date operateTime;
	/**
	* 作业员
	*/
	@Column(name = "OPREATE_EMP")
	@JsonProperty("opreateEmp")
	private String opreateEmp;
	/**
	* 烘烤开始时间
	*/
	@Column(name = "OVEN_BEGIN")
	@JsonProperty("ovenBegin")
	private Date ovenBegin;
	/**
	* 预计结束时间
	*/
	@Column(name = "OVEN_END")
	@JsonProperty("ovenEnd")
	private Date ovenEnd;
	/**
	* 烤箱状态
	*/
	@Column(name = "OVEN_STATUS")
	@JsonProperty("ovenStatus")
	private String ovenStatus;
	/**
	* 烤箱温度
	*/
	@Column(name = "OVEN_TEMP")
	@JsonProperty("ovenTemp")
	private BigDecimal ovenTemp;
	/**
	* 烘烤设定时间
	*/
	@Column(name = "OVEN_TIMING")
	@JsonProperty("ovenTiming")
	private BigDecimal ovenTiming;
	/**
	* MSD规则
	*/
	@Column(name = "RULE_ID")
	@JsonProperty("ruleId")
	private String ruleId;
	/**
	* 烤箱ID
	*/
	@Column(name = "OVEN_ID")
	@JsonProperty("ovenId")
	private String ovenId;
	/**
	* 烤箱编码
	*/
	@Column(name = "OVEN_SN")
	@JsonProperty("ovenSn")
	private String ovenSn;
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

	public String getIsOccupy() {
		return this.isOccupy;
	}

	public void setIsOccupy(String isOccupy) {
		this.isOccupy = isOccupy;
	}

	public Date getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Date operateTime) {
		this.operateTime = operateTime;
	}

	public String getOpreateEmp() {
		return this.opreateEmp;
	}

	public void setOpreateEmp(String opreateEmp) {
		this.opreateEmp = opreateEmp;
	}

	public Date getOvenBegin() {
		return this.ovenBegin;
	}

	public void setOvenBegin(Date ovenBegin) {
		this.ovenBegin = ovenBegin;
	}

	public Date getOvenEnd() {
		return this.ovenEnd;
	}

	public void setOvenEnd(Date ovenEnd) {
		this.ovenEnd = ovenEnd;
	}

	public String getOvenStatus() {
		return this.ovenStatus;
	}

	public void setOvenStatus(String ovenStatus) {
		this.ovenStatus = ovenStatus;
	}

	public BigDecimal getOvenTemp() {
		return this.ovenTemp;
	}

	public void setOvenTemp(BigDecimal ovenTemp) {
		this.ovenTemp = ovenTemp;
	}

	public BigDecimal getOvenTiming() {
		return this.ovenTiming;
	}

	public void setOvenTiming(BigDecimal ovenTiming) {
		this.ovenTiming = ovenTiming;
	}

	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public String getOvenId() {
		return this.ovenId;
	}

	public void setOvenId(String ovenId) {
		this.ovenId = ovenId;
	}

	public String getOvenSn() {
		return this.ovenSn;
	}

	public void setOvenSn(String ovenSn) {
		this.ovenSn = ovenSn;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}