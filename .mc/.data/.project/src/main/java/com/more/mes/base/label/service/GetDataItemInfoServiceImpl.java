
package com.more.mes.base.label.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板----获取数据项配置信息
 * @Description 打印模板----获取数据项配置信息
 * @ClassName GetDataItemInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetDataItemInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
        HttpServletRequest request = context.getRequest();
        String labelId = request.getParameter("labelId");
        List<Map<String, Object>> itemList = null;
        //List<Map<String, Object>> itemList2 = null ;
        try
        {
          itemList = new BussTemplateDao().getTemplateList(labelId, context);

          
          //TODO itemList2 = BussTemplate.getMlPackagingRulesList(labelId, dataAuth);
        } catch (Exception e) {
        	log.error(e);
            return DataUtils.fail("ERROR" + e.getMessage());
        }
//        modelAction.setAjaxList(itemList);
//        modelAction.setAjaxString(resStr);
//        if (itemList2 != null && !itemList2.isEmpty())
//        {
//          map = itemList2.get(0);
//        }
//        modelAction.setAjaxMap(map);
        return DataUtils.CommonData(itemList);
      }
}
