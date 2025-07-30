package moredev.productionctrl.packmanage.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：包装作业下的包装策略模型
* @author lgh
* 2023-07-31
*/
@BussVirtualTable
@DataVersion
public class ViewPackageStrategyInfo   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 包装层级
	*/
	@BussVirtualColumn(alias = "PACK_LEVEL")
	@JsonProperty("packLevel")
	private String packLevel;
	/**
	* 包装名称
	*/
	@BussVirtualColumn(alias = "LEVEL_NAME")
	@JsonProperty("levelName")
	private String levelName;
	/**
	* 包装容量
	*/
	@BussVirtualColumn(alias = "PACK_QTY")
	@JsonProperty("packQty")
	private BigDecimal packQty;
	/**
	* 标签名称
	*/
	@BussVirtualColumn(alias = "LABEL_NAME")
	@JsonProperty("labelName")
	private String labelName;
	/**
	* 校验条码规则
	*/
	@BussVirtualColumn(alias = "SN_CHECK_RULE_NAME")
	@JsonProperty("snCheckRuleName")
	private String snCheckRuleName;
	/**
	* 生成条码规则
	*/
	@BussVirtualColumn(alias = "SN_GEN_RULE_NAME")
	@JsonProperty("snGenRuleName")
	private String snGenRuleName;
	/**
	* 标签打印
	*/
	@BussVirtualColumn(alias = "PRINT_LABEL")
	@JsonProperty("printLabel")
	private String printLabel;
	/**
	* 是否打印标志
	*/
	@BussVirtualColumn(alias = "IS_PRINT_FLAG")
	@JsonProperty("isPrintFlag")
	private String isPrintFlag;
	/**
	* 打印设备
	*/
	@BussVirtualColumn(alias = "PRINT_DEVECE")
	@JsonProperty("printDevece")
	private String printDevece;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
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

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getPackLevel() {
		return this.packLevel;
	}

	public void setPackLevel(String packLevel) {
		this.packLevel = packLevel;
	}

	public String getLevelName() {
		return this.levelName;
	}

	public void setLevelName(String levelName) {
		this.levelName = levelName;
	}

	public BigDecimal getPackQty() {
		return this.packQty;
	}

	public void setPackQty(BigDecimal packQty) {
		this.packQty = packQty;
	}

	public String getLabelName() {
		return this.labelName;
	}

	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}

	public String getSnCheckRuleName() {
		return this.snCheckRuleName;
	}

	public void setSnCheckRuleName(String snCheckRuleName) {
		this.snCheckRuleName = snCheckRuleName;
	}

	public String getSnGenRuleName() {
		return this.snGenRuleName;
	}

	public void setSnGenRuleName(String snGenRuleName) {
		this.snGenRuleName = snGenRuleName;
	}

	public String getPrintLabel() {
		return this.printLabel;
	}

	public void setPrintLabel(String printLabel) {
		this.printLabel = printLabel;
	}

	public String getIsPrintFlag() {
		return this.isPrintFlag;
	}

	public void setIsPrintFlag(String isPrintFlag) {
		this.isPrintFlag = isPrintFlag;
	}

	public String getPrintDevece() {
		return this.printDevece;
	}

	public void setPrintDevece(String printDevece) {
		this.printDevece = printDevece;
	}


}