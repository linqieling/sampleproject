package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：生产实时信息虚拟表模型
 * @author lj
 * 2024-05-16
 */
@BussVirtualTable
@DataVersion
public class ViewProductRealTime {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* QUERY_FLAG
	*/
	@BussVirtualColumn(alias = "QUERY_FLAG")
	@JsonProperty("queryFlag")
	private String queryFlag;
	/**
	* QUERY_SN
	*/
	@BussVirtualColumn(alias = "QUERY_SN")
	@JsonProperty("querySn")
	private String querySn;
	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 制令单
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 制令单1
	*/
	@BussVirtualColumn(alias = "MO_NUMBER1")
	@JsonProperty("moNumber1")
	private String moNumber1;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 产品版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 客户
	*/
	@BussVirtualColumn(alias = "CUSTOMER")
	@JsonProperty("customer")
	private String customer;
	/**
	* 客户ID
	*/
	@BussVirtualColumn(alias = "CUSTOMER_ID")
	@JsonProperty("customerId")
	private String customerId;
	/**
	* BOMID
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 生产面别
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* 生产面别编码
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 投入数量
	*/
	@BussVirtualColumn(alias = "INPUT_QTY")
	@JsonProperty("inputQty")
	private BigDecimal inputQty;
	/**
	* 产出数量
	*/
	@BussVirtualColumn(alias = "OUTPUT_QTY")
	@JsonProperty("outputQty")
	private BigDecimal outputQty;
	/**
	* 报废数
	*/
	@BussVirtualColumn(alias = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* 开立时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 实际开工时间
	*/
	@BussVirtualColumn(alias = "ACTUAL_START_TIME")
	@JsonProperty("actualStartTime")
	private Date actualStartTime;
	/**
	* 预计开工时间
	*/
	@BussVirtualColumn(alias = "PLAN_START_TIME")
	@JsonProperty("planStartTime")
	private Date planStartTime;
	/**
	* 工单计划数
	*/
	@BussVirtualColumn(alias = "PRODUCT_COUNT")
	@JsonProperty("productCount")
	private BigDecimal productCount;
	/**
	* 品名
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 工单号
	*/
	@BussVirtualColumn(alias = "PROJECT_NO1")
	@JsonProperty("projectNo1")
	private String projectNo1;
	/**
	* 销售单号
	*/
	@BussVirtualColumn(alias = "SALES_NO")
	@JsonProperty("salesNo")
	private String salesNo;
	/**
	* PRODUCT_SEQ
	*/
	@BussVirtualColumn(alias = "PRODUCT_SEQ")
	@JsonProperty("productSeq")
	private String productSeq;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getQueryFlag() {
		return this.queryFlag;
	}

	public void setQueryFlag(String queryFlag) {
		this.queryFlag = queryFlag;
	}

	public String getQuerySn() {
		return this.querySn;
	}

	public void setQuerySn(String querySn) {
		this.querySn = querySn;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getMoNumber1() {
		return this.moNumber1;
	}

	public void setMoNumber1(String moNumber1) {
		this.moNumber1 = moNumber1;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getCustomer() {
		return this.customer;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public String getCustomerId() {
		return this.customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getInputQty() {
		return this.inputQty;
	}

	public void setInputQty(BigDecimal inputQty) {
		this.inputQty = inputQty;
	}

	public BigDecimal getOutputQty() {
		return this.outputQty;
	}

	public void setOutputQty(BigDecimal outputQty) {
		this.outputQty = outputQty;
	}

	public BigDecimal getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getActualStartTime() {
		return this.actualStartTime;
	}

	public void setActualStartTime(Date actualStartTime) {
		this.actualStartTime = actualStartTime;
	}

	public Date getPlanStartTime() {
		return this.planStartTime;
	}

	public void setPlanStartTime(Date planStartTime) {
		this.planStartTime = planStartTime;
	}

	public BigDecimal getProductCount() {
		return this.productCount;
	}

	public void setProductCount(BigDecimal productCount) {
		this.productCount = productCount;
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

	public String getProjectNo1() {
		return this.projectNo1;
	}

	public void setProjectNo1(String projectNo1) {
		this.projectNo1 = projectNo1;
	}

	public String getSalesNo() {
		return this.salesNo;
	}

	public void setSalesNo(String salesNo) {
		this.salesNo = salesNo;
	}

	public String getProductSeq() {
		return this.productSeq;
	}

	public void setProductSeq(String productSeq) {
		this.productSeq = productSeq;
	}


}