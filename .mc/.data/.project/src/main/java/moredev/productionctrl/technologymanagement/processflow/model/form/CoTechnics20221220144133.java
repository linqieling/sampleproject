package moredev.productionctrl.technologymanagement.processflow.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.fw.api.orm.annotation.BussVirtualColumn;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;

/**
* 描述：工艺信息主表模型
* @author wx
* 2023-05-05
*/
@Table("T_CO_TECHNICS")
public class CoTechnics20221220144133  extends CoTechnics   {

	/**
	* USER1
	*/
	@BussVirtualColumn(alias = "USER1")
	@JsonProperty("user1")
	private java.lang.Object user1;
	/**
	* PRODUCT_STEP1
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP1")
	@JsonProperty("productStep1")
	private java.lang.Object productStep1;
	/**
	* PRODUCT_SIDE1
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE1")
	@JsonProperty("productSide1")
	private java.lang.Object productSide1;
	/**
	* USER
	*/
	@BussVirtualColumn(alias = "USER")
	@JsonProperty("user")
	private java.lang.Object user;
	/**
	* TECHNICS_NAME1
	*/
	@BussVirtualColumn(alias = "TECHNICS_NAME1")
	@JsonProperty("technicsName1")
	private java.lang.Object technicsName1;

	public java.lang.Object getUser1() {
		return this.user1;
	}

	public void setUser1(java.lang.Object user1) {
		this.user1 = user1;
	}

	public java.lang.Object getProductStep1() {
		return this.productStep1;
	}

	public void setProductStep1(java.lang.Object productStep1) {
		this.productStep1 = productStep1;
	}

	public java.lang.Object getProductSide1() {
		return this.productSide1;
	}

	public void setProductSide1(java.lang.Object productSide1) {
		this.productSide1 = productSide1;
	}

	public java.lang.Object getUser() {
		return this.user;
	}

	public void setUser(java.lang.Object user) {
		this.user = user;
	}

	public java.lang.Object getTechnicsName1() {
		return this.technicsName1;
	}

	public void setTechnicsName1(java.lang.Object technicsName1) {
		this.technicsName1 = technicsName1;
	}


}