package moredev.productionctrl.productioncontrol.productinput.service;

import java.math.BigDecimal;
import java.util.List;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.productionctrl.productioncontrol.model.entity.WipDcItemInfo;
import moredev.productionctrl.productioncontrol.productinput.model.form.ProductInputForm;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

public interface IPassIngStationService extends BaseService<WipTracking> {
	/**
	 * 
	 * @MethodName: checkDcItem
	 * @Description: 校验是否存在数采项目
	 * @author WZY
	 * @return Object
	 * @date 2023-04-7 19:21:19
	 */
	Object checkDcItem(ProductInputForm form);

	/**
	 * 
	 * @MethodName: saveProDcItem
	 * @Description: 保存产品数采项目
	 * @author WZY
	 * @return Object
	 * @date 2023-04-10 19:21:19
	 */
	Object saveProDcItem(List<WipDcItemInfo> dcItemInfos);

	/**
	 * 
	 * @MethodName: getTrackingInfo
	 * @Description: 获取制令单等信息
	 * @author WZY
	 * @return Object
	 * @date 2023-04-7 19:21:19
	 */
	Object getTrackingInfo(ProductInputForm form);

	/**
	 * 
	 * @MethodName: passSaveSnAct
	 * @Description: 产品过站
	 * @author WZY
	 * @return Object
	 * @date 2023-04-10 19:21:19
	 */
	Object passSaveSnAct(ProductInputForm form);

	/**
	 * 
	 * @MethodName: checkErrorCode
	 * @Description: 校验输入的是否是不良代码
	 * @author WZY
	 * @return Object
	 * @date 2023-04-10 19:21:19
	 */
	Object checkErrorCode(ProductInputForm form);

	/**
	 * 
	 * @Description:根据工序Id获取过站数
	 * @author hqj
	 * @date 2023年9月18日 下午4:36:12
	 * @param groupId
	 * @param dataAuth
	 * @return
	 */
	BigDecimal getPassStationNum(String groupId, String dataAuth);

}
