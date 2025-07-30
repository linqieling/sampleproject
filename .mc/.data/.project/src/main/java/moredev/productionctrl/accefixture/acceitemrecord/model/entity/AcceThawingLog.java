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
 * 描述：PM_辅料回温记录表模型
 * @author ztf
 * 2024-02-25
 */
@Table("T_ACCE_THAWING_LOG")
@DataVersion
public class AcceThawingLog implements BaseDomain {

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
	* 回温时长下限min
	*/
	@Column(name = "THAWING_MIN")
	@JsonProperty("thawingMin")
	private BigDecimal thawingMin;
	/**
	* 回温时长上限min
	*/
	@Column(name = "THAWING_MAX")
	@JsonProperty("thawingMax")
	private BigDecimal thawingMax;
	/**
	* 最大回温次数
	*/
	@Column(name = "THAWING_COUNT_MAX")
	@JsonProperty("thawingCountMax")
	private BigDecimal thawingCountMax;
	/**
	* 回温衰减%
	*/
	@Column(name = "THAWING_DECAY")
	@JsonProperty("thawingDecay")
	private BigDecimal thawingDecay;
	/**
	* 回温放行Y/N
	*/
	@Column(name = "THAWING_PASS")
	@JsonProperty("thawingPass")
	private String thawingPass;
	/**
	* 回温次数
	*/
	@Column(name = "THAWING_COUNT")
	@JsonProperty("thawingCount")
	private BigDecimal thawingCount;
	/**
	* 回温放行说明
	*/
	@Column(name = "THAWING_PASS_MEMO")
	@JsonProperty("thawingPassMemo")
	private String thawingPassMemo;
	/**
	* 回温放行时间
	*/
	@Column(name = "THAWING_PASS_TIME")
	@JsonProperty("thawingPassTime")
	private Date thawingPassTime;
	/**
	* 回温开始时间
	*/
	@Column(name = "THAWING_BEGIN")
	@JsonProperty("thawingBegin")
	private Date thawingBegin;
	/**
	* 回温结束时间
	*/
	@Column(name = "THAWING_END")
	@JsonProperty("thawingEnd")
	private Date thawingEnd;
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
	* 已回温时长(min)
	*/
	@BussVirtualColumn(alias = "THAWING_LENGTH")
	@JsonProperty("thawingLength")
	private String thawingLength;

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

	public BigDecimal getThawingMin() {
		return this.thawingMin;
	}

	public void setThawingMin(BigDecimal thawingMin) {
		this.thawingMin = thawingMin;
	}

	public BigDecimal getThawingMax() {
		return this.thawingMax;
	}

	public void setThawingMax(BigDecimal thawingMax) {
		this.thawingMax = thawingMax;
	}

	public BigDecimal getThawingCountMax() {
		return this.thawingCountMax;
	}

	public void setThawingCountMax(BigDecimal thawingCountMax) {
		this.thawingCountMax = thawingCountMax;
	}

	public BigDecimal getThawingDecay() {
		return this.thawingDecay;
	}

	public void setThawingDecay(BigDecimal thawingDecay) {
		this.thawingDecay = thawingDecay;
	}

	public String getThawingPass() {
		return this.thawingPass;
	}

	public void setThawingPass(String thawingPass) {
		this.thawingPass = thawingPass;
	}

	public BigDecimal getThawingCount() {
		return this.thawingCount;
	}

	public void setThawingCount(BigDecimal thawingCount) {
		this.thawingCount = thawingCount;
	}

	public String getThawingPassMemo() {
		return this.thawingPassMemo;
	}

	public void setThawingPassMemo(String thawingPassMemo) {
		this.thawingPassMemo = thawingPassMemo;
	}

	public Date getThawingPassTime() {
		return this.thawingPassTime;
	}

	public void setThawingPassTime(Date thawingPassTime) {
		this.thawingPassTime = thawingPassTime;
	}

	public Date getThawingBegin() {
		return this.thawingBegin;
	}

	public void setThawingBegin(Date thawingBegin) {
		this.thawingBegin = thawingBegin;
	}

	public Date getThawingEnd() {
		return this.thawingEnd;
	}

	public void setThawingEnd(Date thawingEnd) {
		this.thawingEnd = thawingEnd;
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

	public String getThawingLength() {
		return this.thawingLength;
	}

	public void setThawingLength(String thawingLength) {
		this.thawingLength = thawingLength;
	}


}