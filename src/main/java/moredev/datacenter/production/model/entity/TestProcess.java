package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_测试工序直通率模型
* @author wy
* 2023-09-11
*/
@BussVirtualTable
@DataVersion
public class TestProcess   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 线体
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 制令单
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 线体名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 产品名称
	*/
	@BussVirtualColumn(alias = "MODEL_NAME")
	@JsonProperty("modelName")
	private String modelName;
	/**
	* 产品规格
	*/
	@BussVirtualColumn(alias = "MODEL_SPEC")
	@JsonProperty("modelSpec")
	private String modelSpec;
	/**
	* 产品版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 测试工序
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 测试总量
	*/
	@BussVirtualColumn(alias = "TOTAL_NUM")
	@JsonProperty("totalNum")
	private BigDecimal totalNum;
	/**
	* 合格数量
	*/
	@BussVirtualColumn(alias = "OK_NUM")
	@JsonProperty("okNum")
	private BigDecimal okNum;
	/**
	* 不合格数量
	*/
	@BussVirtualColumn(alias = "NG_NUM")
	@JsonProperty("ngNum")
	private BigDecimal ngNum;
	/**
	* 直通率
	*/
	@BussVirtualColumn(alias = "DIRECT_RATE")
	@JsonProperty("directRate")
	private BigDecimal directRate;
	/**
	* 统计日期
	*/
	@BussVirtualColumn(alias = "STATIS_DATE")
	@JsonProperty("statisDate")
	private Date statisDate;
	/**
	* STATIS_DATE_CHOOSE
	*/
	@BussVirtualColumn(alias = "STATIS_DATE_CHOOSE")
	@JsonProperty("statisDateChoose")
	private Date statisDateChoose;
	/**
	* EDIT_TIME
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* STATIS_DATE_CHAR
	*/
	@BussVirtualColumn(alias = "STATIS_DATE_CHAR")
	@JsonProperty("statisDateChar")
	private String statisDateChar;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelName() {
		return this.modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getModelSpec() {
		return this.modelSpec;
	}

	public void setModelSpec(String modelSpec) {
		this.modelSpec = modelSpec;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public BigDecimal getTotalNum() {
		return this.totalNum;
	}

	public void setTotalNum(BigDecimal totalNum) {
		this.totalNum = totalNum;
	}

	public BigDecimal getOkNum() {
		return this.okNum;
	}

	public void setOkNum(BigDecimal okNum) {
		this.okNum = okNum;
	}

	public BigDecimal getNgNum() {
		return this.ngNum;
	}

	public void setNgNum(BigDecimal ngNum) {
		this.ngNum = ngNum;
	}

	public BigDecimal getDirectRate() {
		return this.directRate;
	}

	public void setDirectRate(BigDecimal directRate) {
		this.directRate = directRate;
	}

	public Date getStatisDate() {
		return this.statisDate;
	}

	public void setStatisDate(Date statisDate) {
		this.statisDate = statisDate;
	}

	public Date getStatisDateChoose() {
		return this.statisDateChoose;
	}

	public void setStatisDateChoose(Date statisDateChoose) {
		this.statisDateChoose = statisDateChoose;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getStatisDateChar() {
		return this.statisDateChar;
	}

	public void setStatisDateChar(String statisDateChar) {
		this.statisDateChar = statisDateChar;
	}


}