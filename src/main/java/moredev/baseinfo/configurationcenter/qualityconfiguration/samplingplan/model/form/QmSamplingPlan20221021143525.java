package moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.buss.db.baseinfo.qm.sample.QmSamplingPlan;

/**
* 描述：PM_抽样方案模型
* @author lgh
* 2022-12-20
*/
@Table("T_QM_SAMPLING_PLAN")
public class QmSamplingPlan20221021143525  extends QmSamplingPlan   {

	/**
	* USERNAME
	*/
	@BussVirtualColumn(alias = "USERNAME")
	@JsonProperty("username")
	private java.lang.Object username;
	/**
	* NAME
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private java.lang.Object name;
	/**
	* NAME1
	*/
	@BussVirtualColumn(alias = "NAME1")
	@JsonProperty("name1")
	private java.lang.Object name1;

	public java.lang.Object getUsername() {
		return this.username;
	}

	public void setUsername(java.lang.Object username) {
		this.username = username;
	}

	public java.lang.Object getName() {
		return this.name;
	}

	public void setName(java.lang.Object name) {
		this.name = name;
	}

	public java.lang.Object getName1() {
		return this.name1;
	}

	public void setName1(java.lang.Object name1) {
		this.name1 = name1;
	}


}