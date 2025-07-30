package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.vo;

import com.more.buss.db.wmsinfo.inventory.WmsInventoryDetail;

/**
 * 描述：盘点单明细信息表vo模型
 * 
 * @author wzy 2022-11-22
 */
public class InventoryDetailVo extends WmsInventoryDetail {

	private String docNo;

	public String getDocNo() {
		return docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

}
