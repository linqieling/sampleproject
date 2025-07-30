
package com.more.mes.base.template.func;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.split.PrintLog;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.template.dao.BussCodePrintDao;
import com.more.mes.common.utils.print.PrintHelper;

import moredev.common.cls.ScmTempPrint;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import net.bytebuddy.asm.Advice.This;

public class SaveBatchReprint implements FuncService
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
    	String jsnStr = context.getRequestPostData(request);
    	DaoSupport daoSupport = context.getDaoSupport();
    	JSONObject jsonObject = new JSONObject(jsnStr);
    	String itemSn = jsonObject.optString("itemSn");
    	String itemCode = jsonObject.optString("itemCode");
    	String itemNum = jsonObject.optString("itemNum");
    	String addType = jsonObject.optString("addType");
    	String labelId = jsonObject.optString("labelId");
    	String labelVal = jsonObject.optString("labelVal");
    	String labelInfo = jsonObject.optString("labelInfo");
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	String userId = context.getUserPrincipal().getUserId();
    	Map<String, Object> resMap = new HashMap<String, Object>();
    	try {
    		String splitSource = "1";
			BussTemplateDao bussTemplateDao = new BussTemplateDao();
			Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, itemSn, dataAuth, addType, context);
			if(addType.equals("3")) {
				JSONArray optJSONArray = jsonObject.optJSONArray("labelInfo");
				List labelInfos =  optJSONArray.toList();
				labelDetailInfo.put("resultList", labelInfos);
			}
			//标签子集数据
			List<Map<String, Object>> subList = new ArrayList<Map<String,Object>>();
			
			// 模板是否是清单打印
			Map<String, Object> temMap = (Map<String, Object>) labelDetailInfo.get("labelData");
			String isDocFlag = StrKit.toString(temMap.get("DOC_FLAG"));
			if("Y".equals(isDocFlag)) {
				// 数据项数据
				List<Map<String, Object>> resultList = (List<Map<String, Object>>) labelDetailInfo.get("resultList");
				//获取子集数据源
				List<Map<String,Object>> moreSourceByScm = bussTemplateDao.getMoreSourceByScm(labelId, dataAuth);
				String identicalKey;
				if(null !=moreSourceByScm && moreSourceByScm.size() > 0 ) {
					//获取自己数据源的sql语句
					String sqlText;
					PrintHelper helper = new PrintHelper();
					for (Map<String, Object> map : resultList) {
						for (Entry<String, Object> entry : map.entrySet()) {
							//单个标签子集数据
							Map<String, Object> subMap = new HashMap<String, Object>();
							for (Map<String, Object> subsetMap : moreSourceByScm) {
								//获取数据项名称
								String dataItemsName = StrKit.toString(subsetMap.get("DATA_ITEMS_NAME"));
								if(entry.equals(dataItemsName)) {
									//获取查询sql
									sqlText = StrKit.toString(subsetMap.get("SQL_TEXT"));
									//获取
									//获取打印数据-子集数据源信息
									List<Map<String,Object>> subLabelInfo = bussTemplateDao.getSubLabelInfo(labelId, sqlText, 
											StrKit.toString(entry.getValue()),subsetMap.get("DATA_ITEMS_ALIAS").toString(), dataAuth);
									subMap.put(entry.getKey(), subLabelInfo);
									subMap.put("maxCount",subLabelInfo.size());
									subMap.put("minCount",0);
									break;
								}
							}
							subList.add(subMap);
						}
					}
				}
			}
			labelDetailInfo.put("subList", subList);
			 String [] a = labelInfo.split("\\{");
		      for(int i=1;i<a.length;i++) {
		    		String b = a[i].substring(0, a[i].indexOf("}"));
		    		String labelValue = "{"+b+"}";
		    		saveLabelDetailInfo(labelId, itemCode,itemSn, dataAuth,userId, itemNum, addType, labelValue,splitSource,daoSupport);
		    }
			ScmTempPrint scmTempPrint = new ScmTempPrint(); 
			resMap =scmTempPrint.generateHtml(labelDetailInfo,0,0); 
			return (T) resMap;
				
			} catch (Exception e) {
				// TODO: handle exception
				log.error("打印失败",e);
				return (T)Result.fail("打印失败");
			}
	}
    
    public Map<String, Object> saveLabelDetailInfo(String labelId, String itemCode, String itemSn, String dataAuth,
			String userId, String itemNum, String addType, String labelVal, String splitSource,DaoSupport daoSupport) {
    	Map<String, Object> labelMap = new HashMap<String, Object>();
    	String  loginName = ServiceFacade.getDaoSupport().queryForObject("select login_name from sy_user where id = ?",new Object[] {userId}, String.class);
    	BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
    	try {
    		String idString = IdKit.randomUUID().replaceAll("-", "");
    		// 料号为空
    					if (StringUtils.isBlank(itemCode)) {
    						JSONObject jsonValue = new JSONObject(labelVal);
    						Map<String, Object> labelSourceInfo = bussCodePrintDao.getLabelSourceInfo(labelId, dataAuth);
    						if(null!=labelSourceInfo && labelSourceInfo.size()>0) {
    							String numAlias = StrKit.toString(labelSourceInfo.get("NUM_ALIAS"));
    							String codeAlias = StrKit.toString(labelSourceInfo.get("CODE_ALIAS"));
    							//获取标签数据项信息
    							List<Map<String,Object>> labelDataInfo = bussCodePrintDao.getLabelDataInfo(labelId, dataAuth);
    							if (StringUtils.isNotBlank(numAlias)) {
    								for (int i = 0; i < labelDataInfo.size(); i++) {
    									Map<String, Object> temp = labelDataInfo.get(i);
    									if (temp.get("COLUMN_NAME") != null && temp.get("COLUMN_NAME").equals(numAlias)) {
    										numAlias = temp.get("DATA_ITEMS_NAME").toString();
    										break;
    									}
    								}
    							}
    							if (StringUtils.isNotBlank(codeAlias)) {
    								for (int i = 0; i < labelDataInfo.size(); i++) {
    									Map<String, Object> temp = labelDataInfo.get(i);
    									if (temp.get("COLUMN_NAME") != null && temp.get("COLUMN_NAME").equals(codeAlias)) {
    										codeAlias = temp.get("DATA_ITEMS_NAME").toString();
    										break;
    									}
    								}
    							}

    							if (jsonValue.has(numAlias)) {
    								//itemNum = jsonValue.getString(numAlias);
    								itemNum = jsonValue.get(numAlias).toString();
    							}
    							if (jsonValue.has(codeAlias)) {
    								//itemCode = jsonValue.getString(codeAlias);
    								itemCode = jsonValue.get(codeAlias).toString();
    							}
    						}
    					}

    					PrintLog printLog = new PrintLog();
    					printLog.setDataAuth(dataAuth);
    					printLog.setCreateUser(userId);
    					printLog.setCreateTime(DateKit.currentTime());
    					printLog.setId(idString);
    					printLog.setPrintSource("1");
    					printLog.setPrintType(addType);
    					printLog.setTemplateId(labelId);
    					printLog.setItemSn(itemSn);
    					if(!StringUtils.isBlank(itemNum)) {
    						BigDecimal tempNum = new BigDecimal(itemNum);
    						printLog.setItemQty(tempNum);
    					}
    					printLog.setPrintConteent(labelVal);
    					printLog.setItemCode(itemCode);
    					printLog.setPrintConteent(labelVal);
    					daoSupport.insert(printLog);
    					if(StringUtils.isNotBlank(itemSn)) {
    						CoItemSnLog coItemSnLog  =new CoItemSnLog();
    						coItemSnLog.setDataAuth(dataAuth);
    						coItemSnLog.setCreateUser(userId);
    						coItemSnLog.setCreateTime(new Date());
    						coItemSnLog.setId(IdKit.randomUUID().replaceAll("-", ""));
    						coItemSnLog.setItemSn(itemSn);
    						if(!StringUtils.isBlank(itemNum)) {
    							BigDecimal tempNum = new BigDecimal(itemNum);
    							coItemSnLog.setItemQty(tempNum);
    						}

    						coItemSnLog.setEmpName(loginName);
    						coItemSnLog.setOperateType("清单打印");
    						coItemSnLog.setItemCode(itemCode);
    						daoSupport.insert(coItemSnLog);
    					}
    					labelMap.put("code", "200");
    					return labelMap;
    				} catch (Exception e) {
    					// TODO: handle exception
    					log.error("条码打印失败"+e.getMessage());
    					
    					labelMap.put("code", "500");
    					e.printStackTrace();
    					throw e;
    				}
    		    	
    		    }
}
