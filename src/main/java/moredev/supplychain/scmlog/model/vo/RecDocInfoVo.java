package moredev.supplychain.scmlog.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2024年1月19日 下午4:50:02
 */
public class RecDocInfoVo {

	@Column(name = "INCODE")
	@JsonProperty("inCode")
	private String inCode;

	@Column(name = "CREATE_TIME")
	@JsonProperty("createTime")
	private String createTime;

	@Column(name = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;

	@Column(name = "SALES_STATUS")
	@JsonProperty("salesStatus")
	private String salesStatus;

	public String getInCode() {
		return inCode;
	}

	public void setInCode(String inCode) {
		this.inCode = inCode;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getSalesStatus() {
		return salesStatus;
	}

	public void setSalesStatus(String salesStatus) {
		this.salesStatus = salesStatus;
	}

}

