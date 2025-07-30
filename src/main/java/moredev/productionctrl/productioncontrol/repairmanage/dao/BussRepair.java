package moredev.productionctrl.productioncontrol.repairmanage.dao;

import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;

/**
 * 
 * @ClassName: BussRepair
 * @Description: 产品维修公用类
 * @author wangxiang
 * @date 2022-11-17 16:51:17
 */
public class BussRepair {

	
	/**
	 * @Description: 新增产品不良信息
	 * @Param: ProductErrorModel 产品不良实体类
	 * @Author: csj
	 * @ChangeLog: 2021-04-01 csj 创建方法
	 */
	public static void saveProductError(WipError errorModel) {
		
		ServiceFacade.getDaoSupport().insert(errorModel);
	}

}
