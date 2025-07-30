package moredev.datacenter.kbcode.producecode.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：备料看板_生产领料单信息模型
 * @author lgh
 * 2024-02-29
 */
@Table("T_KB_PRODUCE_DOC_INFO")
@DataVersion
public class KbProduceDocInfo implements BaseDomain {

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
	* 单据号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 计划出库时间
	*/
	@Column(name = "PLAN_OUT_DATE")
	@JsonProperty("planOutDate")
	private String planOutDate;
	/**
	* 拣货状态
	*/
	@Column(name = "PICK_PRODUCT_STATUS")
	@JsonProperty("pickProductStatus")
	private String pickProductStatus;
	/**
	* 拣货种类数量
	*/
	@Column(name = "PICK_PRODUCT_TYPE_NUM")
	@JsonProperty("pickProductTypeNum")
	private BigDecimal pickProductTypeNum;
	/**
	* 物料种类数量
	*/
	@Column(name = "ITEM_TYPE_NUM")
	@JsonProperty("itemTypeNum")
	private BigDecimal itemTypeNum;
	/**
	* 完成种类
	*/
	@Column(name = "OVER_ITEM_TYPE_NUM")
	@JsonProperty("overItemTypeNum")
	private BigDecimal overItemTypeNum;
	/**
	* 备料进度
	*/
	@Column(name = "PRODUCE_PERSEN")
	@JsonProperty("producePersen")
	private String producePersen;
	/**
	* 是否紧急
	*/
	@Column(name = "IS_URGENT")
	@JsonProperty("isUrgent")
	private String isUrgent;
	/**
	* 仓库ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;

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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getPlanOutDate() {
		return this.planOutDate;
	}

	public void setPlanOutDate(String planOutDate) {
		this.planOutDate = planOutDate;
	}

	public String getPickProductStatus() {
		return this.pickProductStatus;
	}

	public void setPickProductStatus(String pickProductStatus) {
		this.pickProductStatus = pickProductStatus;
	}

	public BigDecimal getPickProductTypeNum() {
		return this.pickProductTypeNum;
	}

	public void setPickProductTypeNum(BigDecimal pickProductTypeNum) {
		this.pickProductTypeNum = pickProductTypeNum;
	}

	public BigDecimal getItemTypeNum() {
		return this.itemTypeNum;
	}

	public void setItemTypeNum(BigDecimal itemTypeNum) {
		this.itemTypeNum = itemTypeNum;
	}

	public BigDecimal getOverItemTypeNum() {
		return this.overItemTypeNum;
	}

	public void setOverItemTypeNum(BigDecimal overItemTypeNum) {
		this.overItemTypeNum = overItemTypeNum;
	}

	public String getProducePersen() {
		return this.producePersen;
	}

	public void setProducePersen(String producePersen) {
		this.producePersen = producePersen;
	}

	public String getIsUrgent() {
		return this.isUrgent;
	}

	public void setIsUrgent(String isUrgent) {
		this.isUrgent = isUrgent;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}


}