package moredev.productionctrl.packmanage.packtacticsset.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：包装策略详情表模型
 * @author yuqian
 * 2024-02-25
 */
@Table("T_PACK_TACTICS_DETAIL")
@DataVersion
public class PackTacticsDetail implements BaseDomain {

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
	* 标签模板
	*/
	@Column(name = "LABEL_ID")
	@JsonProperty("labelId")
	private String labelId;
	/**
	* 层级名称
	*/
	@Column(name = "LEVEL_NAME")
	@JsonProperty("levelName")
	private String levelName;
	/**
	* 清单模板
	*/
	@Column(name = "LIST_ID")
	@JsonProperty("listId")
	private String listId;
	/**
	* 在线打印
	*/
	@Column(name = "ONLINE_PRINT")
	@JsonProperty("onlinePrint")
	private String onlinePrint;
	/**
	* 包装层级
	*/
	@Column(name = "PACK_LEVEL")
	@JsonProperty("packLevel")
	private String packLevel;
	/**
	* 包装容量
	*/
	@Column(name = "PACK_QTY")
	@JsonProperty("packQty")
	private BigDecimal packQty;
	/**
	* 包装重量G
	*/
	@Column(name = "PACK_WEIGHT")
	@JsonProperty("packWeight")
	private BigDecimal packWeight;
	/**
	* 重量偏差%
	*/
	@Column(name = "PACK_WEIGHT_OFFSET")
	@JsonProperty("packWeightOffset")
	private BigDecimal packWeightOffset;
	/**
	* 标签打印
	*/
	@Column(name = "PRINT_LABEL")
	@JsonProperty("printLabel")
	private String printLabel;
	/**
	* 清单打印
	*/
	@Column(name = "PRINT_LIST")
	@JsonProperty("printList")
	private String printList;
	/**
	* 校验规则ID
	*/
	@Column(name = "SN_CHECK_RULE")
	@JsonProperty("snCheckRule")
	private String snCheckRule;
	/**
	* 生成规则ID
	*/
	@Column(name = "SN_GEN_RULE")
	@JsonProperty("snGenRule")
	private String snGenRule;
	/**
	* 策略ID
	*/
	@Column(name = "TACTICS_ID")
	@JsonProperty("tacticsId")
	private String tacticsId;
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

	public String getLabelId() {
		return this.labelId;
	}

	public void setLabelId(String labelId) {
		this.labelId = labelId;
	}

	public String getLevelName() {
		return this.levelName;
	}

	public void setLevelName(String levelName) {
		this.levelName = levelName;
	}

	public String getListId() {
		return this.listId;
	}

	public void setListId(String listId) {
		this.listId = listId;
	}

	public String getOnlinePrint() {
		return this.onlinePrint;
	}

	public void setOnlinePrint(String onlinePrint) {
		this.onlinePrint = onlinePrint;
	}

	public String getPackLevel() {
		return this.packLevel;
	}

	public void setPackLevel(String packLevel) {
		this.packLevel = packLevel;
	}

	public BigDecimal getPackQty() {
		return this.packQty;
	}

	public void setPackQty(BigDecimal packQty) {
		this.packQty = packQty;
	}

	public BigDecimal getPackWeight() {
		return this.packWeight;
	}

	public void setPackWeight(BigDecimal packWeight) {
		this.packWeight = packWeight;
	}

	public BigDecimal getPackWeightOffset() {
		return this.packWeightOffset;
	}

	public void setPackWeightOffset(BigDecimal packWeightOffset) {
		this.packWeightOffset = packWeightOffset;
	}

	public String getPrintLabel() {
		return this.printLabel;
	}

	public void setPrintLabel(String printLabel) {
		this.printLabel = printLabel;
	}

	public String getPrintList() {
		return this.printList;
	}

	public void setPrintList(String printList) {
		this.printList = printList;
	}

	public String getSnCheckRule() {
		return this.snCheckRule;
	}

	public void setSnCheckRule(String snCheckRule) {
		this.snCheckRule = snCheckRule;
	}

	public String getSnGenRule() {
		return this.snGenRule;
	}

	public void setSnGenRule(String snGenRule) {
		this.snGenRule = snGenRule;
	}

	public String getTacticsId() {
		return this.tacticsId;
	}

	public void setTacticsId(String tacticsId) {
		this.tacticsId = tacticsId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}