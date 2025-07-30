package moredev.mesinfo.productionplan.productiontasks.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：数据字典生产阶别虚拟表模型
* @author wzy
* 2023-02-27
*/
@BussVirtualTable
public class ViemDictProductStep   {

	/**
	* MKEY
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* VAL
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;

	public String getMkey() {
		return this.mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getVal() {
		return this.val;
	}

	public void setVal(String val) {
		this.val = val;
	}


}