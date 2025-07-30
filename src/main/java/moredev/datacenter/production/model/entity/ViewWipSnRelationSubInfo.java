package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品组别关联父子信息虚拟表模型
 * @author lj
 * 2024-07-16
 */
@BussVirtualTable
@DataVersion
public class ViewWipSnRelationSubInfo {

	/**
	* 板号
	*/
	@BussVirtualColumn(alias = "PANAL_NO")
	@JsonProperty("panalNo")
	private BigDecimal panalNo;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 关联数量
	*/
	@BussVirtualColumn(alias = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* 产品SN
	*/
	@BussVirtualColumn(alias = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 关联ID
	*/
	@BussVirtualColumn(alias = "SN_RELID")
	@JsonProperty("snRelid")
	private String snRelid;
	/**
	* 板边条码
	*/
	@BussVirtualColumn(alias = "PANEL_SN")
	@JsonProperty("panelSn")
	private String panelSn;
	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public BigDecimal getPanalNo() {
		return this.panalNo;
	}

	public void setPanalNo(BigDecimal panalNo) {
		this.panalNo = panalNo;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public BigDecimal getLinkQty() {
		return this.linkQty;
	}

	public void setLinkQty(BigDecimal linkQty) {
		this.linkQty = linkQty;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getSnRelid() {
		return this.snRelid;
	}

	public void setSnRelid(String snRelid) {
		this.snRelid = snRelid;
	}

	public String getPanelSn() {
		return this.panelSn;
	}

	public void setPanelSn(String panelSn) {
		this.panelSn = panelSn;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}