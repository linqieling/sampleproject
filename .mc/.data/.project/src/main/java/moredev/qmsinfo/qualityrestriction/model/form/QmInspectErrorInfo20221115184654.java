package moredev.qmsinfo.qualityrestriction.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectErrorInfo;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_检验单不良处理信息模型
* @author yy
* 2023-01-04
*/
@Table("T_QM_INSPECT_ERROR_INFO")
public class QmInspectErrorInfo20221115184654  extends QmInspectErrorInfo   {

	/**
	* ITEM_CODE1
	*/
	@BussVirtualColumn(alias = "ITEM_CODE1")
	@JsonProperty("itemCode1")
	private java.lang.Object itemCode1;

	public java.lang.Object getItemCode1() {
		return this.itemCode1;
	}

	public void setItemCode1(java.lang.Object itemCode1) {
		this.itemCode1 = itemCode1;
	}


}