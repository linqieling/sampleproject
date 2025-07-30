package com.more.buss.db.parameterconfig;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_参数配置模型
* @author yq
* 2022-09-05
*/
@Table("T_SYS_PARAMETER_INI")
public class SysParameterIni171130  extends SysParameterIni   {
	public SysParameterIni171130() {
		
	}

	public SysParameterIni171130(String dataAuth, String delFlag, String prgName, String vrClass, String vrDefValue,
			String vrDesc, String vrFlag, String vrFunc, String vrItem, String vrMemo, String vrName, Integer vrOrder,
			String vrType, String vrValue) {
		super();
		// TODO Auto-generated constructor stub
	}

	/**
	* NAME2
	*/
	@BussVirtualColumn(alias = "NAME2")
	@JsonProperty("name2")
	private java.lang.Object name2;

	public java.lang.Object getName2() {
		return this.name2;
	}

	public void setName2(java.lang.Object name2) {
		this.name2 = name2;
	}


}