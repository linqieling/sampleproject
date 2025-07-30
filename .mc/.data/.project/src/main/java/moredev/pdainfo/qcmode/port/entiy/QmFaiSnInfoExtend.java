package moredev.pdainfo.qcmode.port.entiy;

import com.more.fw.api.orm.annotation.DataVersion;
import com.more.fw.api.orm.annotation.Table;

import moredev.qmsinfo.faimodule.model.entity.QmFaiSnInfo;


/**
 * @author lgh
 *
 */
@Table("T_QM_FAI_SN_INFO")
@DataVersion
public class QmFaiSnInfoExtend extends QmFaiSnInfo{
	
	private String qcTimeStr;
	
	private String createTimeStr;
	
	private String editTimeStr;
	
	private String testTimeStr;

	public String getQcTimeStr() {
		return qcTimeStr;
	}

	public void setQcTimeStr(String qcTimeStr) {
		this.qcTimeStr = qcTimeStr;
	}

	public String getCreateTimeStr() {
		return createTimeStr;
	}

	public void setCreateTimeStr(String createTimeStr) {
		this.createTimeStr = createTimeStr;
	}

	public String getEditTimeStr() {
		return editTimeStr;
	}

	public void setEditTimeStr(String editTimeStr) {
		this.editTimeStr = editTimeStr;
	}

	public String getTestTimeStr() {
		return testTimeStr;
	}

	public void setTestTimeStr(String testTimeStr) {
		this.testTimeStr = testTimeStr;
	}
	
	

}
