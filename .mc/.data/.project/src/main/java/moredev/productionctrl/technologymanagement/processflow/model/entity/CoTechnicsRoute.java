package moredev.productionctrl.technologymanagement.processflow.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：工艺流程信息表模型
 * @author wx
 * 2024-02-25
 */
@Table("T_CO_TECHNICS_ROUTE")
@DataVersion
public class CoTechnicsRoute implements BaseDomain {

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
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 制令单投入工序ID
	*/
	@Column(name = "MO_INPUT_ID")
	@JsonProperty("moInputId")
	private String moInputId;
	/**
	* 制令单产出工序ID
	*/
	@Column(name = "MO_OUTPUT_ID")
	@JsonProperty("moOutputId")
	private String moOutputId;
	/**
	* 工单投入工序ID
	*/
	@Column(name = "PO_INPUT_ID")
	@JsonProperty("poInputId")
	private String poInputId;
	/**
	* 工单产出工序ID
	*/
	@Column(name = "PO_OUTPUT_ID")
	@JsonProperty("poOutputId")
	private String poOutputId;
	/**
	* 起始工序ID
	*/
	@Column(name = "START_GROUP_ID")
	@JsonProperty("startGroupId")
	private String startGroupId;
	/**
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 物料关联工序ID
	*/
	@Column(name = "ITEM_CONNECT_ID")
	@JsonProperty("itemConnectId")
	private String itemConnectId;
	/**
	* 结序工序ID
	*/
	@Column(name = "END_GROUP_ID")
	@JsonProperty("endGroupId")
	private String endGroupId;
	/**
	* 回流焊开始工序
	*/
	@Column(name = "REFLOW_START")
	@JsonProperty("reflowStart")
	private String reflowStart;
	/**
	* 印刷工序
	*/
	@Column(name = "PRINTER_GROUP")
	@JsonProperty("printerGroup")
	private String printerGroup;
	/**
	* FAI生成工序
	*/
	@Column(name = "FAI_GROUP")
	@JsonProperty("faiGroup")
	private String faiGroup;
	/**
	* FQC生成工序
	*/
	@Column(name = "FQC_GROUP")
	@JsonProperty("fqcGroup")
	private String fqcGroup;
	/**
	* 老化开始工序
	*/
	@Column(name = "AGING_START")
	@JsonProperty("agingStart")
	private String agingStart;
	/**
	* 老化结束工序
	*/
	@Column(name = "AGING_END")
	@JsonProperty("agingEnd")
	private String agingEnd;
	/**
	* 流程节点JSON信息
	*/
	@Column(name = "ROUTE_JSON")
	@JsonProperty("routeJson")
	private String routeJson;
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

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMoInputId() {
		return this.moInputId;
	}

	public void setMoInputId(String moInputId) {
		this.moInputId = moInputId;
	}

	public String getMoOutputId() {
		return this.moOutputId;
	}

	public void setMoOutputId(String moOutputId) {
		this.moOutputId = moOutputId;
	}

	public String getPoInputId() {
		return this.poInputId;
	}

	public void setPoInputId(String poInputId) {
		this.poInputId = poInputId;
	}

	public String getPoOutputId() {
		return this.poOutputId;
	}

	public void setPoOutputId(String poOutputId) {
		this.poOutputId = poOutputId;
	}

	public String getStartGroupId() {
		return this.startGroupId;
	}

	public void setStartGroupId(String startGroupId) {
		this.startGroupId = startGroupId;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getItemConnectId() {
		return this.itemConnectId;
	}

	public void setItemConnectId(String itemConnectId) {
		this.itemConnectId = itemConnectId;
	}

	public String getEndGroupId() {
		return this.endGroupId;
	}

	public void setEndGroupId(String endGroupId) {
		this.endGroupId = endGroupId;
	}

	public String getReflowStart() {
		return this.reflowStart;
	}

	public void setReflowStart(String reflowStart) {
		this.reflowStart = reflowStart;
	}

	public String getPrinterGroup() {
		return this.printerGroup;
	}

	public void setPrinterGroup(String printerGroup) {
		this.printerGroup = printerGroup;
	}

	public String getFaiGroup() {
		return this.faiGroup;
	}

	public void setFaiGroup(String faiGroup) {
		this.faiGroup = faiGroup;
	}

	public String getFqcGroup() {
		return this.fqcGroup;
	}

	public void setFqcGroup(String fqcGroup) {
		this.fqcGroup = fqcGroup;
	}

	public String getAgingStart() {
		return this.agingStart;
	}

	public void setAgingStart(String agingStart) {
		this.agingStart = agingStart;
	}

	public String getAgingEnd() {
		return this.agingEnd;
	}

	public void setAgingEnd(String agingEnd) {
		this.agingEnd = agingEnd;
	}

	public String getRouteJson() {
		return this.routeJson;
	}

	public void setRouteJson(String routeJson) {
		this.routeJson = routeJson;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}