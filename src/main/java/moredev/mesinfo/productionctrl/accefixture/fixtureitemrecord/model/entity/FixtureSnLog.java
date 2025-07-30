package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制具SN操作记录模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_FIXTURE_SN_LOG")
@DataVersion
public class FixtureSnLog implements BaseDomain {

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
	* 作业员名字
	*/
	@Column(name = "EMP_NAME")
	@JsonProperty("empName")
	private String empName;
	/**
	* 平整度 μm
	*/
	@Column(name = "FLATNESS")
	@JsonProperty("flatness")
	private BigDecimal flatness;
	/**
	* 旧平整度 μm
	*/
	@Column(name = "FLATNESS_OLD")
	@JsonProperty("flatnessOld")
	private BigDecimal flatnessOld;
	/**
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具料号ID(物料料号ID)
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 辅料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 制具类型
	*/
	@Column(name = "ITEM_TYPE_DESC")
	@JsonProperty("itemTypeDesc")
	private String itemTypeDesc;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 作业代码
	*/
	@Column(name = "OPERATE_CODE")
	@JsonProperty("operateCode")
	private String operateCode;
	/**
	* 作业类型
	*/
	@Column(name = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 作业方式
	*/
	@Column(name = "OPERATE_WAY")
	@JsonProperty("operateWay")
	private String operateWay;
	/**
	* 制具状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 中心张力 N/cm
	*/
	@Column(name = "TENSION_C")
	@JsonProperty("tensionC")
	private BigDecimal tensionC;
	/**
	* 旧中心张力 N/cm
	*/
	@Column(name = "TENSION_C_OLD")
	@JsonProperty("tensionCOld")
	private BigDecimal tensionCOld;
	/**
	* 左下张力 N/cm
	*/
	@Column(name = "TENSION_LB")
	@JsonProperty("tensionLb")
	private BigDecimal tensionLb;
	/**
	* 旧左下张力 N/cm
	*/
	@Column(name = "TENSION_LB_OLD")
	@JsonProperty("tensionLbOld")
	private BigDecimal tensionLbOld;
	/**
	* 左上张力 N/cm
	*/
	@Column(name = "TENSION_LT")
	@JsonProperty("tensionLt")
	private BigDecimal tensionLt;
	/**
	* 旧左上张力 N/cm
	*/
	@Column(name = "TENSION_LT_OLD")
	@JsonProperty("tensionLtOld")
	private BigDecimal tensionLtOld;
	/**
	* 右下张力 N/cm
	*/
	@Column(name = "TENSION_RB")
	@JsonProperty("tensionRb")
	private BigDecimal tensionRb;
	/**
	* 旧右下张力 N/cm
	*/
	@Column(name = "TENSION_RB_OLD")
	@JsonProperty("tensionRbOld")
	private BigDecimal tensionRbOld;
	/**
	* 右上张力 N/cm
	*/
	@Column(name = "TENSION_RT")
	@JsonProperty("tensionRt")
	private BigDecimal tensionRt;
	/**
	* 旧右上张力 N/cm
	*/
	@Column(name = "TENSION_RT_OLD")
	@JsonProperty("tensionRtOld")
	private BigDecimal tensionRtOld;
	/**
	* 厚度 μm
	*/
	@Column(name = "TINCKNESS")
	@JsonProperty("tinckness")
	private BigDecimal tinckness;
	/**
	* 旧厚度 μm
	*/
	@Column(name = "TINCKNESS_OLD")
	@JsonProperty("tincknessOld")
	private BigDecimal tincknessOld;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 供应商
	*/
	@Column(name = "SUPPERLIER")
	@JsonProperty("supperlier")
	private String supperlier;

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

	public String getEmpName() {
		return this.empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public BigDecimal getFlatness() {
		return this.flatness;
	}

	public void setFlatness(BigDecimal flatness) {
		this.flatness = flatness;
	}

	public BigDecimal getFlatnessOld() {
		return this.flatnessOld;
	}

	public void setFlatnessOld(BigDecimal flatnessOld) {
		this.flatnessOld = flatnessOld;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemTypeDesc() {
		return this.itemTypeDesc;
	}

	public void setItemTypeDesc(String itemTypeDesc) {
		this.itemTypeDesc = itemTypeDesc;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getOperateCode() {
		return this.operateCode;
	}

	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getOperateWay() {
		return this.operateWay;
	}

	public void setOperateWay(String operateWay) {
		this.operateWay = operateWay;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getTensionC() {
		return this.tensionC;
	}

	public void setTensionC(BigDecimal tensionC) {
		this.tensionC = tensionC;
	}

	public BigDecimal getTensionCOld() {
		return this.tensionCOld;
	}

	public void setTensionCOld(BigDecimal tensionCOld) {
		this.tensionCOld = tensionCOld;
	}

	public BigDecimal getTensionLb() {
		return this.tensionLb;
	}

	public void setTensionLb(BigDecimal tensionLb) {
		this.tensionLb = tensionLb;
	}

	public BigDecimal getTensionLbOld() {
		return this.tensionLbOld;
	}

	public void setTensionLbOld(BigDecimal tensionLbOld) {
		this.tensionLbOld = tensionLbOld;
	}

	public BigDecimal getTensionLt() {
		return this.tensionLt;
	}

	public void setTensionLt(BigDecimal tensionLt) {
		this.tensionLt = tensionLt;
	}

	public BigDecimal getTensionLtOld() {
		return this.tensionLtOld;
	}

	public void setTensionLtOld(BigDecimal tensionLtOld) {
		this.tensionLtOld = tensionLtOld;
	}

	public BigDecimal getTensionRb() {
		return this.tensionRb;
	}

	public void setTensionRb(BigDecimal tensionRb) {
		this.tensionRb = tensionRb;
	}

	public BigDecimal getTensionRbOld() {
		return this.tensionRbOld;
	}

	public void setTensionRbOld(BigDecimal tensionRbOld) {
		this.tensionRbOld = tensionRbOld;
	}

	public BigDecimal getTensionRt() {
		return this.tensionRt;
	}

	public void setTensionRt(BigDecimal tensionRt) {
		this.tensionRt = tensionRt;
	}

	public BigDecimal getTensionRtOld() {
		return this.tensionRtOld;
	}

	public void setTensionRtOld(BigDecimal tensionRtOld) {
		this.tensionRtOld = tensionRtOld;
	}

	public BigDecimal getTinckness() {
		return this.tinckness;
	}

	public void setTinckness(BigDecimal tinckness) {
		this.tinckness = tinckness;
	}

	public BigDecimal getTincknessOld() {
		return this.tincknessOld;
	}

	public void setTincknessOld(BigDecimal tincknessOld) {
		this.tincknessOld = tincknessOld;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getSupperlier() {
		return this.supperlier;
	}

	public void setSupperlier(String supperlier) {
		this.supperlier = supperlier;
	}


}