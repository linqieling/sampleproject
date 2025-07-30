package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：辅料回温虚拟表模型
 * @author lj
 * 2024-05-16
 */
@BussVirtualTable
@DataVersion
public class ViewAcceThawing {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 回温时长下限(min)
	*/
	@BussVirtualColumn(alias = "THAWING_MIN")
	@JsonProperty("thawingMin")
	private String thawingMin;
	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建用户
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 辅料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 辅料料号ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 辅料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 辅料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 辅料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 回温放行
	*/
	@BussVirtualColumn(alias = "THAWING_PASS")
	@JsonProperty("thawingPass")
	private String thawingPass;
	/**
	* 回温次数
	*/
	@BussVirtualColumn(alias = "THAWING_COUNT")
	@JsonProperty("thawingCount")
	private BigDecimal thawingCount;
	/**
	* 最大回温次数
	*/
	@BussVirtualColumn(alias = "THAWING_COUNT_MAX")
	@JsonProperty("thawingCountMax")
	private BigDecimal thawingCountMax;
	/**
	* 回温开始时间
	*/
	@BussVirtualColumn(alias = "THAWING_BEGIN")
	@JsonProperty("thawingBegin")
	private String thawingBegin;
	/**
	* 回温结束时间
	*/
	@BussVirtualColumn(alias = "THAWING_END")
	@JsonProperty("thawingEnd")
	private String thawingEnd;
	/**
	* THAWING_MIN_START
	*/
	@BussVirtualColumn(alias = "THAWING_MIN_START")
	@JsonProperty("thawingMinStart")
	private BigDecimal thawingMinStart;
	/**
	* 回温时长上限(min)
	*/
	@BussVirtualColumn(alias = "THAWING_MAX")
	@JsonProperty("thawingMax")
	private BigDecimal thawingMax;
	/**
	* 回温衰减(%)
	*/
	@BussVirtualColumn(alias = "THAWING_DECAY")
	@JsonProperty("thawingDecay")
	private BigDecimal thawingDecay;
	/**
	* 辅料类型
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 回温状态
	*/
	@BussVirtualColumn(alias = "THAWING_STATUS")
	@JsonProperty("thawingStatus")
	private String thawingStatus;
	/**
	* 已回温时长(min)
	*/
	@BussVirtualColumn(alias = "THAWING_LENGTH")
	@JsonProperty("thawingLength")
	private BigDecimal thawingLength;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getThawingMin() {
		return this.thawingMin;
	}

	public void setThawingMin(String thawingMin) {
		this.thawingMin = thawingMin;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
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

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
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

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	public BigDecimal getThawingCountMax() {
		return this.thawingCountMax;
	}

	public void setThawingCountMax(BigDecimal thawingCountMax) {
		this.thawingCountMax = thawingCountMax;
	}

	public String getThawingBegin() {
		return this.thawingBegin;
	}

	public void setThawingBegin(String thawingBegin) {
		this.thawingBegin = thawingBegin;
	}

	public String getThawingEnd() {
		return this.thawingEnd;
	}

	public void setThawingEnd(String thawingEnd) {
		this.thawingEnd = thawingEnd;
	}

	public BigDecimal getThawingMinStart() {
		return this.thawingMinStart;
	}

	public void setThawingMinStart(BigDecimal thawingMinStart) {
		this.thawingMinStart = thawingMinStart;
	}

	public BigDecimal getThawingMax() {
		return this.thawingMax;
	}

	public void setThawingMax(BigDecimal thawingMax) {
		this.thawingMax = thawingMax;
	}

	public BigDecimal getThawingDecay() {
		return this.thawingDecay;
	}

	public void setThawingDecay(BigDecimal thawingDecay) {
		this.thawingDecay = thawingDecay;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getThawingStatus() {
		return this.thawingStatus;
	}

	public void setThawingStatus(String thawingStatus) {
		this.thawingStatus = thawingStatus;
	}

	public BigDecimal getThawingLength() {
		return this.thawingLength;
	}

	public void setThawingLength(BigDecimal thawingLength) {
		this.thawingLength = thawingLength;
	}


}