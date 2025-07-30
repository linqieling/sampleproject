package moredev.wmsinfo.receivemanagement.products.service;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.service.ReceiveDocService;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月17日 上午9:58:30
 */
public class ProductsReceiveService extends ReceiveDocService {

	@Override
	public String getItemCodeId(WmsReceiveItem receiveItem) {
		return receiveItem.getModelCodeId();
	}

}

