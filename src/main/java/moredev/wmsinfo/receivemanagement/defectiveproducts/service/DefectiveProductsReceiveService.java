package moredev.wmsinfo.receivemanagement.defectiveproducts.service;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.service.ReceiveDocService;

/**
 * @Description:完工不良品入库服务类
 * @version 1.0
 * @author hqj
 * @date 2022年12月8日 下午4:48:05
 */
public class DefectiveProductsReceiveService extends ReceiveDocService {

	@Override
	public String getItemCodeId(WmsReceiveItem receiveItem) {
		return receiveItem.getModelCodeId();
	}
}

