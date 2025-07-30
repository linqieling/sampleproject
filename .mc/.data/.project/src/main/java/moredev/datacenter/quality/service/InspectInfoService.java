/**
 * 
 */
package moredev.datacenter.quality.service;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * @InterfaceName: InspectInfoService //类名
 * @Description: 检验单信息Service类 //描述
 * @Authour: gjx
 * @Data: 2024/2/6 14:09
 */
public interface InspectInfoService extends BaseService<QmInspectInfo>{
	
	/*
     * @description:导出Excel
     * @param proSn
     * @param dataAuth
     * @return: java.lang.Object
     * @author: gjx
     * @time: 2024/2/6 14:10
     */
    Object exportExcel(String docNo, String dataAuth, String itemCode);

}
