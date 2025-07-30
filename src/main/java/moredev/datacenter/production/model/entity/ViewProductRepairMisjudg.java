package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品误判比例虚拟表模型
 * @author crx
 * 2024-04-18
 */
@BussVirtualTable
@DataVersion
public class ViewProductRepairMisjudg {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 部门
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 误判比值
	*/
	@BussVirtualColumn(alias = "MISJUDGEPROPORTION")
	@JsonProperty("misjudgeproportion")
	private String misjudgeproportion;
	/**
	* 误判产品数
	*/
	@BussVirtualColumn(alias = "PROSNCOUNT")
	@JsonProperty("prosncount")
	private BigDecimal prosncount;
	/**
	* 产品总数
	*/
	@BussVirtualColumn(alias = "TOTAL")
	@JsonProperty("total")
	private BigDecimal total;

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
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

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getMisjudgeproportion() {
		return this.misjudgeproportion;
	}

	public void setMisjudgeproportion(String misjudgeproportion) {
		this.misjudgeproportion = misjudgeproportion;
	}

	public BigDecimal getProsncount() {
		return this.prosncount;
	}

	public void setProsncount(BigDecimal prosncount) {
		this.prosncount = prosncount;
	}

	public BigDecimal getTotal() {
		return this.total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}


}