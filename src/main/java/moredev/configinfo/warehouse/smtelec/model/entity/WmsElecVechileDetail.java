package moredev.configinfo.warehouse.smtelec.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：仓库电子周转料车货位信息表模型
 * @author zxm
 * 2024-02-25
 */
@Table("T_WMS_ELEC_VECHILE_DETAIL")
@DataVersion
public class WmsElecVechileDetail implements BaseDomain {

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
	* 货位容量
	*/
	@Column(name = "CAPACITY")
	@JsonProperty("capacity")
	private BigDecimal capacity;
	/**
	* 料盘尺寸
	*/
	@Column(name = "ITEM_SIZE")
	@JsonProperty("itemSize")
	private String itemSize;
	/**
	* 说明
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 硬体编码
	*/
	@Column(name = "SHELF_SN")
	@JsonProperty("shelfSn")
	private String shelfSn;
	/**
	* 货位编码
	*/
	@Column(name = "STORAGE_SN")
	@JsonProperty("storageSn")
	private String storageSn;
	/**
	* 料车sn
	*/
	@Column(name = "SKIP_SN")
	@JsonProperty("skipSn")
	private String skipSn;
	/**
	* 灯序列
	*/
	@Column(name = "LAMP_SEQ")
	@JsonProperty("lampSeq")
	private BigDecimal lampSeq;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 料车ID
	*/
	@Column(name = "SKIP_ID")
	@JsonProperty("skipId")
	private String skipId;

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

	public BigDecimal getCapacity() {
		return this.capacity;
	}

	public void setCapacity(BigDecimal capacity) {
		this.capacity = capacity;
	}

	public String getItemSize() {
		return this.itemSize;
	}

	public void setItemSize(String itemSize) {
		this.itemSize = itemSize;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getShelfSn() {
		return this.shelfSn;
	}

	public void setShelfSn(String shelfSn) {
		this.shelfSn = shelfSn;
	}

	public String getStorageSn() {
		return this.storageSn;
	}

	public void setStorageSn(String storageSn) {
		this.storageSn = storageSn;
	}

	public String getSkipSn() {
		return this.skipSn;
	}

	public void setSkipSn(String skipSn) {
		this.skipSn = skipSn;
	}

	public BigDecimal getLampSeq() {
		return this.lampSeq;
	}

	public void setLampSeq(BigDecimal lampSeq) {
		this.lampSeq = lampSeq;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getSkipId() {
		return this.skipId;
	}

	public void setSkipId(String skipId) {
		this.skipId = skipId;
	}


}