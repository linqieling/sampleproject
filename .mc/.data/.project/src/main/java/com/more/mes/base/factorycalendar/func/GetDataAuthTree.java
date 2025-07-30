
package com.more.mes.base.factorycalendar.func;

import java.util.List;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserAuthDetail;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;
import com.more.mes.base.factorycalendar.vo.DeptVo;

/**
 * @Title 查询组织机构树
 * @Description 查询组织机构树
 * @ClassName GetDataAuthTree
 * @Author luoqinghan
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-7 luoqinghan 创建类 
 */
public class GetDataAuthTree implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	//查询组织机构数据
    	FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		//List<UserAuthDetail> userAuthDetails = userPrincipal.getUserAuthDetails();
		String dataAuth = userPrincipal.getDataAuth();
		List<DeptVo> dept = factoryCalendarDao.getDept(dataAuth);
		return (T)Result.success(dept);
	}


}
