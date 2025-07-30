package com.more.mes.common.utils;

import com.more.fw.api.enums.Scope;
import com.more.fw.api.params.AppParamService;
import com.more.fw.sdk.ServiceFacade;

/**
 * AppParamUtil
  * 应用参数工具类
 */

public class AppParamUtil {
	private static AppParamService appParamService = ServiceFacade.getAppParamService();
	
  /**
	*  获取应用参数
    * @param paraName:应用参数名
    * @param scope:作用域  （Scope.PRODUCT 产品级,Scope.PLATFORM 平台级,Scope.BUSS业务级)
    * @param moduleCode:模块编码
    * @param defaultValue:返回参数值，如果不存在/参数禁用/参数值为null，则返回默认值
	*/
	public static String getStringValue(String paraName,Scope scope,String moduleCode,String defaultValue) {
		 String appPath = appParamService.getStringValue(paraName,scope, moduleCode, defaultValue);
		 return appPath;			
	}
}
