package moredev.dockmanagement.mobileterminal.service.impl;

import com.more.fw.api.dict.model.DictData;
import com.more.fw.sdk.ServiceFacade;

import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.mobileterminal.service.TemplateValTranceService;

/**
 * @Description: 字段转换类实现类 当前类直接将数据转为预约成功
 * @version 1.0
 * @author hqj
 * @date 2024年1月24日 上午10:56:20
 */
public class DockStatusDataTranceImpl implements TemplateValTranceService {

	@Override
	public String dataTrance(DockCarAppoint dockCarAppoint, String pushNode) {
		DictData productDictData = ServiceFacade.getDictSource().getProductDictData("RAILWAY_PUSH_NODE",
				pushNode,
				"dock_management");
		String dictVal = "";
		if (null != productDictData) {
			dictVal = productDictData.getValue();
		}
		return dictVal;
	}

}

