package moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品BOM明细日志模型
 * @author wzy
 * 2025-06-16
 */
@Table("T_CO_BOM_DETAIL_LOG")
@DataVersion
public class CoBomDetailLog implements BaseDomain {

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
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* bom表ID
	*/
	@Column(name = "BOM_ID")
	@JsonProperty("bomId")
	private String bomId;
	/**
	* 用料阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 物料单位
	*/
	@Column(name = "ITEM_UNIT")
	@JsonProperty("itemUnit")
	private String itemUnit;
	/**
	* 物料用量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 计量单位组详情ID
	*/
	@Column(name = "UG_DETAIL_ID")
	@JsonProperty("ugDetailId")
	private String ugDetailId;
	/**
	* 总点数
	*/
	@Column(name = "POINT_QTY")
	@JsonProperty("pointQty")
	private BigDecimal pointQty;
	/**
	* 总点位
	*/
	@Column(name = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;
	/**
	* 正面点数
	*/
	@Column(name = "TOP_POINT_QTY")
	@JsonProperty("topPointQty")
	private BigDecimal topPointQty;
	/**
	* 正面点位
	*/
	@Column(name = "TOP_LOCATION")
	@JsonProperty("topLocation")
	private String topLocation;
	/**
	* 反面点数
	*/
	@Column(name = "BOT_POINT_QTY")
	@JsonProperty("botPointQty")
	private BigDecimal botPointQty;
	/**
	* 反面点位
	*/
	@Column(name = "BOT_LOCATION")
	@JsonProperty("botLocation")
	private String botLocation;
	/**
	* 版本
	*/
	@Column(name = "VERSION")
	@JsonProperty("version")
	private String version;
	/**
	* 特性组合ID
	*/
	@Column(name = "ATTR_GROUP_ID")
	@JsonProperty("attrGroupId")
	private String attrGroupId;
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
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 可代替料
	*/
	@BussVirtualColumn(alias = "ITEM_REPLACE")
	@JsonProperty("itemReplace")
	private String itemReplace;
	/**
	* 投料工序
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 投料工序ID
	*/
	@Column(name = "GROUP_CODE_ID")
	@JsonProperty("groupCodeId")
	private String groupCodeId;
	/**
	* 投料管控Y/N
	*/
	@Column(name = "CHECK_FLAG")
	@JsonProperty("checkFlag")
	private String checkFlag;
	/**
	* 物料关联bom
	*/
	@Column(name = "ITEM_BOM_ID")
	@JsonProperty("itemBomId")
	private String itemBomId;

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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getBomId() {
		return this.bomId;
	}

	public void setBomId(String bomId) {
		this.bomId = bomId;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getItemUnit() {
		return this.itemUnit;
	}

	public void setItemUnit(String itemUnit) {
		this.itemUnit = itemUnit;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getUgDetailId() {
		return this.ugDetailId;
	}

	public void setUgDetailId(String ugDetailId) {
		this.ugDetailId = ugDetailId;
	}

	public BigDecimal getPointQty() {
		return this.pointQty;
	}

	public void setPointQty(BigDecimal pointQty) {
		this.pointQty = pointQty;
	}

	public String getPointLocation() {
		return this.pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
	}

	public BigDecimal getTopPointQty() {
		return this.topPointQty;
	}

	public void setTopPointQty(BigDecimal topPointQty) {
		this.topPointQty = topPointQty;
	}

	public String getTopLocation() {
		return this.topLocation;
	}

	public void setTopLocation(String topLocation) {
		this.topLocation = topLocation;
	}

	public BigDecimal getBotPointQty() {
		return this.botPointQty;
	}

	public void setBotPointQty(BigDecimal botPointQty) {
		this.botPointQty = botPointQty;
	}

	public String getBotLocation() {
		return this.botLocation;
	}

	public void setBotLocation(String botLocation) {
		this.botLocation = botLocation;
	}

	public String getVersion() {
		return this.version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getAttrGroupId() {
		return this.attrGroupId;
	}

	public void setAttrGroupId(String attrGroupId) {
		this.attrGroupId = attrGroupId;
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

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemReplace() {
		return this.itemReplace;
	}

	public void setItemReplace(String itemReplace) {
		this.itemReplace = itemReplace;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupCodeId() {
		return this.groupCodeId;
	}

	public void setGroupCodeId(String groupCodeId) {
		this.groupCodeId = groupCodeId;
	}

	public String getCheckFlag() {
		return this.checkFlag;
	}

	public void setCheckFlag(String checkFlag) {
		this.checkFlag = checkFlag;
	}

	public String getItemBomId() {
		return this.itemBomId;
	}

	public void setItemBomId(String itemBomId) {
		this.itemBomId = itemBomId;
	}


}