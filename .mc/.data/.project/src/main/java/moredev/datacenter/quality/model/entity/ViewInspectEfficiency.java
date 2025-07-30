package moredev.datacenter.quality.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：品质检验效率虚拟表模型
* @author cgc
* 2023-03-06
*/
@BussVirtualTable
public class ViewInspectEfficiency   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 搜索时间
	*/
	@BussVirtualColumn(alias = "FIND_TIME")
	@JsonProperty("findTime")
	private Date findTime;
	/**
	* 检验阶别
	*/
	@BussVirtualColumn(alias = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 检验单号
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 检验人
	*/
	@BussVirtualColumn(alias = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 检验数量(实抽数量)
	*/
	@BussVirtualColumn(alias = "REAL_QTY")
	@JsonProperty("realQty")
	private BigDecimal realQty;
	/**
	* 检验耗时(H)
	*/
	@BussVirtualColumn(alias = "TEST_TIME")
	@JsonProperty("testTime")
	private BigDecimal testTime;
	/**
	* 开立时间
	*/
	@BussVirtualColumn(alias = "OPEN_TIME")
	@JsonProperty("openTime")
	private String openTime;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public Date getFindTime() {
		return this.findTime;
	}

	public void setFindTime(Date findTime) {
		this.findTime = findTime;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getRealQty() {
		return this.realQty;
	}

	public void setRealQty(BigDecimal realQty) {
		this.realQty = realQty;
	}

	public BigDecimal getTestTime() {
		return this.testTime;
	}

	public void setTestTime(BigDecimal testTime) {
		this.testTime = testTime;
	}

	public String getOpenTime() {
		return this.openTime;
	}

	public void setOpenTime(String openTime) {
		this.openTime = openTime;
	}


}