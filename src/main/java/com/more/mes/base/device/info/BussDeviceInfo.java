package com.more.mes.base.device.info;

import java.util.Map;

import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: BussDeviceInfo
 * @Description: 设备信息公共类
 * @author wangxiang
 * @date 2022-11-08 18:22:40
 */
public class BussDeviceInfo {

	/**
     * @Description: 修改设备使用次数
     * @Param: deviceSn 设备SN
     * @Param: dataAuth 组织机构
     * @Param: frequency 样本数
     * @Author: wzy
     * @ChangeLog: 2020-9-7 wzy 创建方法
     */
	public static void editUsedTimesBySn(String frequency,String dataAuth,String deviceSn) {
		String upSql =" UPDATE T_CO_DEVICE SET USED_TIMES =COALESCE(USED_TIMES,0)+? "
				+ " WHERE DATA_AUTH = ? AND DEVICE_SN=? ";
		
		ServiceFacade.getDaoSupport().executeSQL(upSql, new Object[] {Integer.valueOf(frequency),dataAuth,deviceSn});
	}

	/**
     * @Description: 获取有效期时间
     * @Param: deviceSn 设备SN
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     */
	public static Map<String, Object> getExpireDate(String deviceSn, String dataAuth) {
		String sql = "  select EXPIRE_DATE from T_CO_DEVICE where DEVICE_SN= ?  and  DATA_AUTH =?";
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {deviceSn, dataAuth});

		return map;
	}
}
