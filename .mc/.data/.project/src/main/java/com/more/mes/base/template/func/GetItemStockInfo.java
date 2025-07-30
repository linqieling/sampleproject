
package com.more.mes.base.template.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.template.dao.BussCodePrintDao;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import net.bytebuddy.asm.Advice.This;

/**
 * 条码打印--回填物料信息
 * @author 罗青寒
 *
 */
public class GetItemStockInfo implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	private final Log log = LogFactory.getLog(This.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	String jsonStr = context.getRequestPostData(request);
    	DaoSupport daoSupport = context.getDaoSupport();
    	JSONObject jsonObject = new JSONObject(jsonStr);
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	String itemSn = jsonObject.optString("itemSn");
    	String labelId = jsonObject.optString("labelId");
    	//类型：1：条码重打，2：拆分打印，3：清单打印
    	String type = jsonObject.optString("type");
    	List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
    	//根据不同的打印获取物料信息
    	String templateInfo = this.getTemplateInfo(labelId, dataAuth, itemSn, type,   resList,daoSupport);
    	if(templateInfo .equals("OK")) {
    		return (T)Result.success("查询成功", resList);
    	}else {
    		return (T)Result.fail(templateInfo);
		}
		
	}
    public String getTemplateInfo(String labelId,String dataAuth,String itemSn,String type,List<Map<String, Object>> resList,DaoSupport daoSupport) {
    	//定义一个map
    	Map<String, Object> labelSourceInfo =new HashMap<String, Object>();
    	List<Map<String, Object>> queryForMapListMsRowMapper = new ArrayList<Map<String, Object>>();
    	//标签数据项
        List<Map<String, Object>> labelList = new ArrayList<Map<String, Object>>();
        List<Map<String,Object>> getdataItemsInfo = new ArrayList<Map<String,Object>>();
        String resStr = "OK"; //返回验证的结果
        boolean paramError = false;
        boolean paramError2 = false;
        String cldSql = "";
        try {
        	BussTemplateDao bussTemplateDao = new BussTemplateDao();
			BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
			//查询标间数据项和标签模板的条码数据项字段的对应信息
			labelList = bussCodePrintDao.getLabelDataInfo(labelId, dataAuth);
			labelList = MapKeyToUpperCase.upperCaseMapList(labelList);
			if(labelList == null ||labelList.size() == 0) {
				resStr = "物料SN不存在";
				return resStr;
			}
			//查询模板数据源物料料号和物料数量的字段
			labelSourceInfo = bussCodePrintDao.getLabelSourceInfo(labelId, dataAuth);
			labelSourceInfo =  MapKeyToUpperCase.upperCaseMap(labelSourceInfo);
			if(labelList == null ||labelList.size() == 0) {
				resStr = "数据源不存在";
				return resStr;
			}
			
			//查询数据项列表
			getdataItemsInfo = bussTemplateDao.getdataItemsInfo(labelId, dataAuth);
			getdataItemsInfo = MapKeyToUpperCase.upperCaseMapList(getdataItemsInfo);
			//打印数据列名
			Map<String, Object> itemsNameInfo = bussCodePrintDao.getItemsNameInfo(labelId, dataAuth);
			if(itemsNameInfo != null && itemsNameInfo.size()!= 0) {
				labelSourceInfo.put("DATA_ITEMS_NUM", itemsNameInfo.get("DATA_ITEMS_NAME"));
            }
            else {
            	labelSourceInfo.put("DATA_ITEMS_NUM", "数量");
            }
			if("2".equals(type)) {
				//判断该物料是否冻结，如果冻结不可拆分
				List<Map<String,Object>> wmsStockInfo = bussCodePrintDao.getWmsStockInfo(itemSn, dataAuth, "1");
				if (null != wmsStockInfo && wmsStockInfo.size() > 0) {
					return "物料已冻结不允许拆分";
                }
			}
			//获取数据项sql并解析
			String itemSql = StrKit.toString(labelSourceInfo.get("SQL_TEXT"));
			String dataAuthStr = "'" + dataAuth + "'";

			itemSql = itemSql.replace("{DATA_AUTH}", dataAuthStr);//组织机构替换
			cldSql= itemSql;
			cldSql = cldSql.replaceAll(";", "");
			cldSql = cldSql.replaceAll("\\{[^{}]+\\}", "?");
            String[] tempSqls = cldSql.split("\\?", -1);
            int tempLen = tempSqls.length - 1;
            // 20180710 判断多个参数是否一致的情况
            List<String> paramList = new ArrayList<String>();
            Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
            Matcher matcher = pattern.matcher(itemSql);
            while (matcher.find()) {
                paramList.add(matcher.group(1));
            }
            if (tempLen != 1) {
                boolean tempFlag = false;
                String tempStr = paramList.get(0);
                for (int i = 1; i < paramList.size(); i++ ) {
                    String tempStr2 = paramList.get(i);
                    if (!tempStr.equals(tempStr2)) {
                        tempFlag = true;
                        break;
                    }
                }
                if (tempFlag == true) {
                    paramError = true;
                    return "传入参数个数与数据源配置不一致"; //SQL解析错误
                }
            }
            Object[] params = new Object[tempLen];
            params[0] = itemSn;
            for (int i = 1; i < tempLen; i++ ) {
                params[i] = itemSn;
            }
            //执行标签数据sql
            queryForMapListMsRowMapper = daoSupport.queryForMapList(cldSql, params);
            queryForMapListMsRowMapper =  MapKeyToUpperCase.upperCaseMapList(queryForMapListMsRowMapper);
            if(queryForMapListMsRowMapper != null && !queryForMapListMsRowMapper.isEmpty()) {
            	if("3".equals(type)) {
            		//清单打印
            		for (int i = 0; i < labelList.size(); i++) {
            			String dataItemName = StrKit.toString(labelList.get(i).get("DATA_ITEMS_NAME"));
                        String colName = StrKit.toString(labelList.get(i).get("COLUMN_NAME"));
                        String otherName = StrKit.toString(labelList.get(i).get("ITEM_ALIAS"));
                        Map<String, Object> resMap = new HashMap<String, Object>();

                        for (int j = 0; j < queryForMapListMsRowMapper.size(); j++ ) {
                            Map<String, Object> tempMap = queryForMapListMsRowMapper.get(j);
                            for (String key : tempMap.keySet()) {
                                String value = StrKit.toString(tempMap.get(key));
                                if (key.equals(colName)) {
                                    resMap.put("CLD_ITEM_ALIAS", otherName);
                                    resMap.put("CLD_ITEM_VALUE", value);
                                    resMap.put("CLD_COLUMN_NAME", dataItemName);
                                }
                            }
                        }
					
                        //获取模板数据项数据源配置
                        List<Map<String,Object>> labelItemInfo = bussCodePrintDao.getLabelItemInfo(labelId, otherName, dataAuth);
                        if(null != labelItemInfo && labelItemInfo.isEmpty()) {
                        	paramError2 = false;
                        	List<Map<String,Object>> dataconfigureInfo = bussCodePrintDao.getDataconfigureInfo(labelId, otherName, dataAuth);
                        	String sql = StrKit.toString(dataconfigureInfo.get(0).get("SQL_TEXT"));
                        	String dataAuthStr2 = "'" + dataAuth + "'";
                        	sql = sql.replace("{DATA_AUTH}", dataAuthStr2);

                            resMap.put("CLD_DISPLAY_WAY", labelItemInfo.get(0).get("DISPLAY_WAY"));
                            resMap.put("CLD_COLUMN_NAME", dataItemName);
                            sql = sql.replaceAll(";", "");
                            sql = sql.replaceAll("\\{[^{}]+\\}", "?");
                            String[] itemSql2s = cldSql.split("\\?", -1);
                            int tempLen2 = itemSql2s.length - 1;
                            // 20180710 判断多个参数是否一致的情况
                            List<String> paramList2 = new ArrayList<String>();
                            Pattern pattern2 = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
                            Matcher matcher2 = pattern.matcher(itemSql);
                            while (matcher.find()) {
                                paramList.add(matcher.group(1));
                            }
                            if (tempLen != 1) {
                                boolean tempFlag = false;
                                String tempStr = paramList.get(0);
                                for (int k = 1; k < paramList.size(); k++ ) {
                                    String tempStr2 = paramList.get(k);
                                    if (!tempStr.equals(tempStr2)) {
                                        tempFlag = true;
                                        break;
                                    }
                                }
                                if (tempFlag == true) {
                                    paramError2 = true;
                                    return "传入参数个数与数据源配置不一致"; //SQL解析错误
                                }
                            }
                            Object[] params2 = new Object[tempLen];
                            params2[0] = itemSn;
                            for (int k = 1; k < tempLen; k++ ) {
                                params2[k] = itemSn;
                            }
                            List<Map<String, Object>> stockList2 = new ArrayList<Map<String, Object>>();
                            List<Map<String,Object>> queryForMapList = daoSupport.queryForMapList(sql, params2);
                            if (queryForMapList != null && !queryForMapList.isEmpty()) {
                                resMap.put("CLD_TITLE_INFO", labelItemInfo);
                                resMap.put("CLD_ITEM_INFO", queryForMapList);
                            }
                        }else {
                        	resMap.put("CLD_DISPLAY_WAY", "0");
                            resMap.put("CLD_TITLE_INFO", null);
                            resMap.put("CLD_ITEM_INFO", null);
						}
                        resList.add(resMap);
            		}
            	}else {
            		// 条码打印 拆分打印
                    for (int i = 0; i < labelList.size(); i++ ) {
						String colName = StrKit.toString(labelList.get(i).get("COLUMN_NAME")).toUpperCase();
                        String otherName = StrKit.toString(labelList.get(i).get("ITEM_ALIAS"));
                        Map<String, Object> resMap = new HashMap<String, Object>();
                        for (int j = 0; j < queryForMapListMsRowMapper.size(); j++ ) {
                            Map<String, Object> tempMap = queryForMapListMsRowMapper.get(j);
                            for (String key : tempMap.keySet()) {
                                String value = StrKit.toString(tempMap.get(key));
                                if (key.equals(colName)) {
                                    resMap.put("CLD_ITEM_ALIAS", otherName);
                                    resMap.put("CLD_ITEM_VALUE", value);
                                    resMap.put("CLD_COLUMN_NAME", colName);
                                }
                            }
                        }
                        for (int k = 0; k < getdataItemsInfo.size(); k++) {
                        	Map<String, Object> dataIteMap = getdataItemsInfo.get(k);
                        	String itemsName = StrKit.toString(dataIteMap.get("DATA_ITEMS_NAME"));
                        	for (String key : dataIteMap.keySet()) {
                        		String value = StrKit.toString(dataIteMap.get(key));
                        		if(value.equals(otherName)) {
                        			resMap.put("CLD_ITEM_NAME", itemsName);
                        		}
							}
                        	
						}
                        resList.add(resMap);
                    }
				}
            }else {
            	resStr = "物料SN不存在,请更换";
			}
		} catch (Exception e) {
			// TODO: handle exception
			log.error(e.getMessage());
		}
        if ("".equals(cldSql) || cldSql == null) {
            resStr = "未配置数据源";
        }
        if (queryForMapListMsRowMapper == null || queryForMapListMsRowMapper.isEmpty()) {
            if (!"".equals(cldSql) && cldSql != null) {
                // 拆分打印 数据源配置错误
                resStr = "数据源配置错误或物料SN不存在";
            }
        }
        if (paramError == true || paramError2 == true) {
            // 参数个数错误
            resStr = "传入参数个数与数据源配置不一致";
        }
        resList.add(labelSourceInfo);
        return resStr;
	}
}
