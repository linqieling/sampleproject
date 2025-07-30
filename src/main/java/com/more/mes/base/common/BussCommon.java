package com.more.mes.base.common;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.common.vo.SyDeptVo;

/**
 * 
 * @ClassName: BussCommon
 * @Description: 公共业务数据接口
 * @author wangxiang
 * @date 2022-09-06 10:06:25
 */
public class BussCommon {

	private static final Logger LOGGER = LoggerFactory.getLogger(BussCommon.class);
	
	
	/**
	 * 
	 * @MethodName: queryDataAuthList
	 * @Description: 获取用户的组织机构列表
	 * @author wangxiang
	 * @param userId
	 * @return List<SyDeptVo>
	 * @date 2022-09-06 10:09:34
	 */
	public  List<SyDeptVo>  queryDataAuthList(String userId){
		
		String sql = "SELECT * FROM SY_DEPT T1 WHERE EXISTS ( SELECT * FROM  SY_DATA_AUTH  T2  WHERE  T2.USER_ID = ? AND T1.ID = T2.DEPT_ID) ";
		
		return	ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {userId}, SyDeptVo.class);
		
	}
}
