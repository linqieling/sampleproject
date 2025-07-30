package moredev.defaultmodule.logisticcenter.warehouseprinting.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.buss.db.split.PrintLog;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM-打印日志表模型
* @author wx
* 2023-01-10
*/
@Table("T_CO_PRINT_LOG")
public class PrintLog20221117165409  extends PrintLog   {

	/**
	* CREATENAME
	*/
	@BussVirtualColumn(alias = "CREATENAME")
	@JsonProperty("createname")
	private java.lang.Object createname;

	public java.lang.Object getCreatename() {
		return this.createname;
	}

	public void setCreatename(java.lang.Object createname) {
		this.createname = createname;
	}


}