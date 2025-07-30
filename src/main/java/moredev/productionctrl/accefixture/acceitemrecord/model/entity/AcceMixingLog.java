package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_辅料搅拌记录表模型
 * @author yjh
 * 2024-02-25
 */
@Table("T_ACCE_MIXING_LOG")
@DataVersion
public class AcceMixingLog implements BaseDomain {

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
	* 辅料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 辅料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 搅拌时长下限min
	*/
	@Column(name = "MIXING_MIN")
	@JsonProperty("mixingMin")
	private BigDecimal mixingMin;
	/**
	* 搅拌结束时间
	*/
	@Column(name = "MIXING_END")
	@JsonProperty("mixingEnd")
	private Date mixingEnd;
	/**
	* 搅拌开始时间
	*/
	@Column(name = "MIXING_BEGIN")
	@JsonProperty("mixingBegin")
	private Date mixingBegin;
	/**
	* 搅拌时长上限min
	*/
	@Column(name = "MIXING_MAX")
	@JsonProperty("mixingMax")
	private BigDecimal mixingMax;
	/**
	* 搅拌放行Y/N
	*/
	@Column(name = "MIXING_PASS")
	@JsonProperty("mixingPass")
	private String mixingPass;
	/**
	* 搅拌放行说明
	*/
	@Column(name = "MIXING_PASS_MEMO")
	@JsonProperty("mixingPassMemo")
	private String mixingPassMemo;
	/**
	* 搅拌放行时间
	*/
	@Column(name = "MIXING_PASS_TIME")
	@JsonProperty("mixingPassTime")
	private Date mixingPassTime;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 已搅拌时长(min)
	*/
	@BussVirtualColumn(alias = "MIXING_LENGTH")
	@JsonProperty("mixingLength")
	private String mixingLength;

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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public BigDecimal getMixingMin() {
		return this.mixingMin;
	}

	public void setMixingMin(BigDecimal mixingMin) {
		this.mixingMin = mixingMin;
	}

	public Date getMixingEnd() {
		return this.mixingEnd;
	}

	public void setMixingEnd(Date mixingEnd) {
		this.mixingEnd = mixingEnd;
	}

	public Date getMixingBegin() {
		return this.mixingBegin;
	}

	public void setMixingBegin(Date mixingBegin) {
		this.mixingBegin = mixingBegin;
	}

	public BigDecimal getMixingMax() {
		return this.mixingMax;
	}

	public void setMixingMax(BigDecimal mixingMax) {
		this.mixingMax = mixingMax;
	}

	public String getMixingPass() {
		return this.mixingPass;
	}

	public void setMixingPass(String mixingPass) {
		this.mixingPass = mixingPass;
	}

	public String getMixingPassMemo() {
		return this.mixingPassMemo;
	}

	public void setMixingPassMemo(String mixingPassMemo) {
		this.mixingPassMemo = mixingPassMemo;
	}

	public Date getMixingPassTime() {
		return this.mixingPassTime;
	}

	public void setMixingPassTime(Date mixingPassTime) {
		this.mixingPassTime = mixingPassTime;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getMixingLength() {
		return this.mixingLength;
	}

	public void setMixingLength(String mixingLength) {
		this.mixingLength = mixingLength;
	}


}