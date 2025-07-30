package moredev.datacenter.kbcode.workshopcode.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：车间看板每小时产出信息模型
 * @author suh
 * 2025-07-02
 */
@BussVirtualTable
@DataVersion
public class KbWorkShopHoursOut {

	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 部门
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
	* 时段
	*/
	@BussVirtualColumn(alias = "HOUR")
	@JsonProperty("hour")
	private Date hour;
	/**
	* 产出数量
	*/
	@BussVirtualColumn(alias = "REPORT_COUNT")
	@JsonProperty("reportCount")
	private BigDecimal reportCount;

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

	public Date getHour() {
		return this.hour;
	}

	public void setHour(Date hour) {
		this.hour = hour;
	}

	public BigDecimal getReportCount() {
		return this.reportCount;
	}

	public void setReportCount(BigDecimal reportCount) {
		this.reportCount = reportCount;
	}


}