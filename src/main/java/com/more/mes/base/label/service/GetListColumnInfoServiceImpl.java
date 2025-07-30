
package com.more.mes.base.label.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板---解析清单数据源
 * @Description 打印模板---解析清单数据源
 * @ClassName GetListColumnInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetListColumnInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
        HttpServletRequest request = context.getRequest();
        String diaplayWay = request.getParameter("diaplayWay");
        String labelSql = request.getParameter("listSql");
        // 数据排列
        Map<String, Object> map = null;
        if ("1".equals(diaplayWay))
        {
          // 列表显示
          map = new HashMap<String, Object>();
          List<String> itemList2 = new ArrayList<String>();
          String resStr = "";
          try
          {
            labelSql = labelSql.trim();
            labelSql = labelSql.toUpperCase();
            labelSql = labelSql.replaceAll("\\s{1,}", " ");
            labelSql = labelSql.replaceAll(";", "");
            String tempSql = "";
            labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
            tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");
          //2020- 11-26 zqh
            String dbtype =FileUtil.getDBType();
            if(dbtype.equals("pg")) {
            	   labelSql = "SELECT * FROM (" + labelSql + ") T LIMIT  1";
            }else {
            	   labelSql = "SELECT * FROM (" + labelSql + ") WHERE ROWNUM=1";
            }
         
           
            //wzy 2021-1-23 表中没有数据时也可以查出字段
    		List<Map<String, Object>> mList = context.getDaoSupport().queryForMapList(labelSql);
    		if (null != mList && mList.size() > 0) {
    			for (Map<String, Object> map2 : mList) {
    				for (String key : map2.keySet()) {
    					if (key.equals("filedName")) {
    						itemList2.add(map2.get(key) + "");
    					}
    				}
    			}
    		} else {
    			resStr = "EMPTY_ERROR";
    		}
          }
          catch (Exception e)
          {
            log.error(e);
            return DataUtils.fail("ERROR" + e.getMessage());
          }
//          modelAction.setAjaxMap(map);
//          modelAction.setAjaxList(itemList2);
//          modelAction.setAjaxString(resStr);

        }else{
          // 数据排列
          map = new HashMap<String, Object>();
          List<Map<String, Object>> itemList = null;
          List itemList2 = new ArrayList<String>();
          String resStr = "";
          try
          {
            labelSql = labelSql.trim();
            labelSql = labelSql.toUpperCase();
            labelSql = labelSql.replaceAll("\\s{1,}", " ");
            labelSql = labelSql.replaceAll(";", "");
            String tempSql = "";
            labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
            tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");
            //2020- 11-26 zqh
            String dbtype =FileUtil.getDBType();
            if(dbtype.equals("pg")) {
            	 labelSql = "SELECT * FROM (" + labelSql + ") WHERE LIMIT 1 ";
            }else {
            	 labelSql = "SELECT * FROM (" + labelSql + ") WHERE ROWNUM=1";
            }
          		List<Map<String, Object>> mList = context.getDaoSupport().queryForMapList(labelSql);
          		if (null != mList && mList.size() > 0) {
          			for (Map<String, Object> map2 : mList) {
          				for (String key : map2.keySet()) {
          					if (key.equals("filedName")) {
          						itemList2.add(map2.get(key));
          					}
          				}
          			}
          		} else {
          			resStr = "EMPTY_ERROR";
          		}
          }
          catch (Exception e)
          {
              log.error(e);
              return DataUtils.fail("ERROR" + e.getMessage());
          }
          if (itemList2.size() > 1)
          {
            resStr = "LEN_ERROR";
          }
//          modelAction.setAjaxMap(map);
//          modelAction.setAjaxList(itemList2);
//          modelAction.setAjaxString(resStr);
        }
        //return modelAction.AJAX;
        return DataUtils.CommonData(map);
      }
}
