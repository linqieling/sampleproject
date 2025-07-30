package moredev.mjlife.mjlife.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：模具寿命信息表模型
 * @author lql
 * 2025-03-10
 */
@Table("T_MJ_LIFE")
@DataVersion
public class MjLife implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 区域
	*/
	@Column(name = "F_AREA")
	@JsonProperty("fArea")
	private String fArea;
	/**
	* 模具编码
	*/
	@Column(name = "F_CODE")
	@JsonProperty("fCode")
	private String fCode;
	/**
	* 模具名称
	*/
	@Column(name = "F_NAME")
	@JsonProperty("fName")
	private String fName;
	/**
	* 模具寿命
	*/
	@Column(name = "F_LIFE_NUM")
	@JsonProperty("fLifeNum")
	private BigDecimal fLifeNum;
	/**
	* 生产数量（年）
	*/
	@Column(name = "F_PRODUCTION_NUM")
	@JsonProperty("fProductionNum")
	private BigDecimal fProductionNum;
	/**
	* 剩余寿命（年）
	*/
	@Column(name = "F_REMAINING_NUM")
	@JsonProperty("fRemainingNum")
	private BigDecimal fRemainingNum;
	/**
	* 生产数量（一月）
	*/
	@Column(name = "F_JAN_PRODUCTION")
	@JsonProperty("fJanProduction")
	private BigDecimal fJanProduction;
	/**
	* 剩余数量（一月）
	*/
	@Column(name = "F_JAN_REMAINING")
	@JsonProperty("fJanRemaining")
	private BigDecimal fJanRemaining;
	/**
	* 生产数量（二月）
	*/
	@Column(name = "F_FEB_PRODUCTION")
	@JsonProperty("fFebProduction")
	private BigDecimal fFebProduction;
	/**
	* 剩余数量（二月）
	*/
	@Column(name = "F_FEB_REMAINING")
	@JsonProperty("fFebRemaining")
	private BigDecimal fFebRemaining;
	/**
	* 生产数量（三月）
	*/
	@Column(name = "F_MAR_PRODUCTION")
	@JsonProperty("fMarProduction")
	private BigDecimal fMarProduction;
	/**
	* 剩余数量（三月）
	*/
	@Column(name = "F_MAR_REMAINING")
	@JsonProperty("fMarRemaining")
	private BigDecimal fMarRemaining;
	/**
	* 生产数量（四月）
	*/
	@Column(name = "F_APR_PRODUCTION")
	@JsonProperty("fAprProduction")
	private BigDecimal fAprProduction;
	/**
	* 剩余数量（四月）
	*/
	@Column(name = "F_APR_REMAINING")
	@JsonProperty("fAprRemaining")
	private BigDecimal fAprRemaining;
	/**
	* 剩余数量（五月）
	*/
	@Column(name = "F_MAY_REMAINING")
	@JsonProperty("fMayRemaining")
	private BigDecimal fMayRemaining;
	/**
	* 剩余数量（六月）
	*/
	@Column(name = "F_JUN_REMAINING")
	@JsonProperty("fJunRemaining")
	private BigDecimal fJunRemaining;
	/**
	* 生产数量（五月）
	*/
	@Column(name = "F_MAY_PRODUCTION")
	@JsonProperty("fMayProduction")
	private BigDecimal fMayProduction;
	/**
	* 生产数量（六月）
	*/
	@Column(name = "F_JUN_PRODUCTION")
	@JsonProperty("fJunProduction")
	private BigDecimal fJunProduction;
	/**
	* 生产数量（七月）
	*/
	@Column(name = "F_JUL_PRODUCTION")
	@JsonProperty("fJulProduction")
	private BigDecimal fJulProduction;
	/**
	* 生产数量（八月）
	*/
	@Column(name = "F_AUG_PRODUCTION")
	@JsonProperty("fAugProduction")
	private BigDecimal fAugProduction;
	/**
	* 生产数量（九月）
	*/
	@Column(name = "F_SEPT_PRODUCTION")
	@JsonProperty("fSeptProduction")
	private BigDecimal fSeptProduction;
	/**
	* 生产数量（十月）
	*/
	@Column(name = "F_OCT_PRODUCTION")
	@JsonProperty("fOctProduction")
	private BigDecimal fOctProduction;
	/**
	* 生产数量（十一月）
	*/
	@Column(name = "F_NOV_PRODUCTION")
	@JsonProperty("fNovProduction")
	private BigDecimal fNovProduction;
	/**
	* 生产数量（十二月）
	*/
	@Column(name = "F_DEC_PRODUCTION")
	@JsonProperty("fDecProduction")
	private BigDecimal fDecProduction;
	/**
	* 剩余数量（七月）
	*/
	@Column(name = "F_JUL_REMAINING")
	@JsonProperty("fJulRemaining")
	private BigDecimal fJulRemaining;
	/**
	* 剩余数量（八月）
	*/
	@Column(name = "F_AUG_REMAINING")
	@JsonProperty("fAugRemaining")
	private BigDecimal fAugRemaining;
	/**
	* 剩余数量（九月）
	*/
	@Column(name = "F_SEPT_REMAINING")
	@JsonProperty("fSeptRemaining")
	private BigDecimal fSeptRemaining;
	/**
	* 剩余数量（十月）
	*/
	@Column(name = "F_OCT_REMAINING")
	@JsonProperty("fOctRemaining")
	private BigDecimal fOctRemaining;
	/**
	* 剩余数量（十一月）
	*/
	@Column(name = "F_NOV_REMAINING")
	@JsonProperty("fNovRemaining")
	private BigDecimal fNovRemaining;
	/**
	* 剩余数量（十二月）
	*/
	@Column(name = "F_DEC_REMAINING")
	@JsonProperty("fDecRemaining")
	private BigDecimal fDecRemaining;
	/**
	* 报警数量
	*/
	@Column(name = "F_WARN_NUM")
	@JsonProperty("fWarnNum")
	private BigDecimal fWarnNum;
	/**
	* 模具的状态：1,生产中，2 在库   3已领用（库存位置）4 保养中，5维修中  6已报废
	*/
	@Column(name = "F_STATUS")
	@JsonProperty("fStatus")
	private String fStatus;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getFArea() {
		return this.fArea;
	}

	public void setFArea(String fArea) {
		this.fArea = fArea;
	}

	public String getFCode() {
		return this.fCode;
	}

	public void setFCode(String fCode) {
		this.fCode = fCode;
	}

	public String getFName() {
		return this.fName;
	}

	public void setFName(String fName) {
		this.fName = fName;
	}

	public BigDecimal getFLifeNum() {
		return this.fLifeNum;
	}

	public void setFLifeNum(BigDecimal fLifeNum) {
		this.fLifeNum = fLifeNum;
	}

	public BigDecimal getFProductionNum() {
		return this.fProductionNum;
	}

	public void setFProductionNum(BigDecimal fProductionNum) {
		this.fProductionNum = fProductionNum;
	}

	public BigDecimal getFRemainingNum() {
		return this.fRemainingNum;
	}

	public void setFRemainingNum(BigDecimal fRemainingNum) {
		this.fRemainingNum = fRemainingNum;
	}

	public BigDecimal getFJanProduction() {
		return this.fJanProduction;
	}

	public void setFJanProduction(BigDecimal fJanProduction) {
		this.fJanProduction = fJanProduction;
	}

	public BigDecimal getFJanRemaining() {
		return this.fJanRemaining;
	}

	public void setFJanRemaining(BigDecimal fJanRemaining) {
		this.fJanRemaining = fJanRemaining;
	}

	public BigDecimal getFFebProduction() {
		return this.fFebProduction;
	}

	public void setFFebProduction(BigDecimal fFebProduction) {
		this.fFebProduction = fFebProduction;
	}

	public BigDecimal getFFebRemaining() {
		return this.fFebRemaining;
	}

	public void setFFebRemaining(BigDecimal fFebRemaining) {
		this.fFebRemaining = fFebRemaining;
	}

	public BigDecimal getFMarProduction() {
		return this.fMarProduction;
	}

	public void setFMarProduction(BigDecimal fMarProduction) {
		this.fMarProduction = fMarProduction;
	}

	public BigDecimal getFMarRemaining() {
		return this.fMarRemaining;
	}

	public void setFMarRemaining(BigDecimal fMarRemaining) {
		this.fMarRemaining = fMarRemaining;
	}

	public BigDecimal getFAprProduction() {
		return this.fAprProduction;
	}

	public void setFAprProduction(BigDecimal fAprProduction) {
		this.fAprProduction = fAprProduction;
	}

	public BigDecimal getFAprRemaining() {
		return this.fAprRemaining;
	}

	public void setFAprRemaining(BigDecimal fAprRemaining) {
		this.fAprRemaining = fAprRemaining;
	}

	public BigDecimal getFMayRemaining() {
		return this.fMayRemaining;
	}

	public void setFMayRemaining(BigDecimal fMayRemaining) {
		this.fMayRemaining = fMayRemaining;
	}

	public BigDecimal getFJunRemaining() {
		return this.fJunRemaining;
	}

	public void setFJunRemaining(BigDecimal fJunRemaining) {
		this.fJunRemaining = fJunRemaining;
	}

	public BigDecimal getFMayProduction() {
		return this.fMayProduction;
	}

	public void setFMayProduction(BigDecimal fMayProduction) {
		this.fMayProduction = fMayProduction;
	}

	public BigDecimal getFJunProduction() {
		return this.fJunProduction;
	}

	public void setFJunProduction(BigDecimal fJunProduction) {
		this.fJunProduction = fJunProduction;
	}

	public BigDecimal getFJulProduction() {
		return this.fJulProduction;
	}

	public void setFJulProduction(BigDecimal fJulProduction) {
		this.fJulProduction = fJulProduction;
	}

	public BigDecimal getFAugProduction() {
		return this.fAugProduction;
	}

	public void setFAugProduction(BigDecimal fAugProduction) {
		this.fAugProduction = fAugProduction;
	}

	public BigDecimal getFSeptProduction() {
		return this.fSeptProduction;
	}

	public void setFSeptProduction(BigDecimal fSeptProduction) {
		this.fSeptProduction = fSeptProduction;
	}

	public BigDecimal getFOctProduction() {
		return this.fOctProduction;
	}

	public void setFOctProduction(BigDecimal fOctProduction) {
		this.fOctProduction = fOctProduction;
	}

	public BigDecimal getFNovProduction() {
		return this.fNovProduction;
	}

	public void setFNovProduction(BigDecimal fNovProduction) {
		this.fNovProduction = fNovProduction;
	}

	public BigDecimal getFDecProduction() {
		return this.fDecProduction;
	}

	public void setFDecProduction(BigDecimal fDecProduction) {
		this.fDecProduction = fDecProduction;
	}

	public BigDecimal getFJulRemaining() {
		return this.fJulRemaining;
	}

	public void setFJulRemaining(BigDecimal fJulRemaining) {
		this.fJulRemaining = fJulRemaining;
	}

	public BigDecimal getFAugRemaining() {
		return this.fAugRemaining;
	}

	public void setFAugRemaining(BigDecimal fAugRemaining) {
		this.fAugRemaining = fAugRemaining;
	}

	public BigDecimal getFSeptRemaining() {
		return this.fSeptRemaining;
	}

	public void setFSeptRemaining(BigDecimal fSeptRemaining) {
		this.fSeptRemaining = fSeptRemaining;
	}

	public BigDecimal getFOctRemaining() {
		return this.fOctRemaining;
	}

	public void setFOctRemaining(BigDecimal fOctRemaining) {
		this.fOctRemaining = fOctRemaining;
	}

	public BigDecimal getFNovRemaining() {
		return this.fNovRemaining;
	}

	public void setFNovRemaining(BigDecimal fNovRemaining) {
		this.fNovRemaining = fNovRemaining;
	}

	public BigDecimal getFDecRemaining() {
		return this.fDecRemaining;
	}

	public void setFDecRemaining(BigDecimal fDecRemaining) {
		this.fDecRemaining = fDecRemaining;
	}

	public BigDecimal getFWarnNum() {
		return this.fWarnNum;
	}

	public void setFWarnNum(BigDecimal fWarnNum) {
		this.fWarnNum = fWarnNum;
	}

	public String getFStatus() {
		return this.fStatus;
	}

	public void setFStatus(String fStatus) {
		this.fStatus = fStatus;
	}


}