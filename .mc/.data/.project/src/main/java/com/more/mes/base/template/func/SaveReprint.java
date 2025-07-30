
package com.more.mes.base.template.func;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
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

import moredev.common.cls.CreatPrintTemp;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import net.bytebuddy.asm.Advice.This;
import sync.SyncBase;

/**
 * 条码打印--scm打印保存
 * @author 罗青寒
 *
 */
public class SaveReprint implements FuncService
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
    	String deptId = context.getUserPrincipal().getDeptId();
    	Map<String, Object> resMap = new HashMap<String, Object>();
    	try {
			String splitSource = "1";
			BussTemplateDao bussTemplateDao = new BussTemplateDao();
			Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, itemSn, dataAuth, addType, context);
			//自定义打印
			if(addType.equals("3")) {
				labelDetailInfo.put("resultList", labelInfo);
			}
			CreatPrintTemp scmTempPrint = new CreatPrintTemp();
			resMap = scmTempPrint.getTempInfo(labelId, itemSn, dataAuth, addType, labelInfo, 1, null, context);
			Map<String, Object> saveLabelDetailInfo = this.saveLabelDetailInfo(labelId, itemCode, itemSn, dataAuth, userId, itemNum, addType, labelVal, splitSource, daoSupport,deptId);
			String code = StrKit.toString(saveLabelDetailInfo.get("code"));
			if("200".equals(code)) {
				return (T) resMap;
			}else {
				return (T)Result.fail("打印失败");
			}
		} catch (Exception e) {
			// TODO: handle exception
			log.error("打印失败"+e.getMessage());
			return (T)Result.fail("打印失败");
		}
		
	}
    
    /**
     * 保存scm打印保存
     */
    public Map<String, Object> saveLabelDetailInfo(String labelId, String itemCode, String itemSn, String dataAuth,
			String userId, String itemNum, String addType, String labelVal, String splitSource,DaoSupport daoSupport,String deptId){
    	UserDetail user = ServiceFacade.getUserDetailService().getUserDetail(userId);
    	Map<String, Object> labelMap = new HashMap<String, Object>();
    	BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
    	try {
			String id = IdKit.randomUUID().replaceAll("-", "");
			if(StringUtils.isBlank(itemCode)) {
				JSONObject jsonObject = new JSONObject(labelVal);
				Map<String, Object> labelSourceInfo = bussCodePrintDao.getLabelSourceInfo(labelId, dataAuth);
				if(null!=labelSourceInfo && labelSourceInfo.size()>0) {
					String numAlias = StrKit.toString(labelSourceInfo.get("NUM_ALIAS"));
					String codeAlias = StrKit.toString(labelSourceInfo.get("CODE_ALIAS"));
					//获取标签数据项信息
					List<Map<String,Object>> labelDataInfo = bussCodePrintDao.getLabelDataInfo(labelId, dataAuth);
					if (StringUtils.isNotBlank(numAlias)) {
						for (int i = 0; i < labelDataInfo.size(); i++) {
							Map<String, Object> temp = labelDataInfo.get(i);
							if (temp.get("COLUMN_NAME").equals(numAlias)) {
								numAlias = temp.get("DATA_ITEMS_NAME").toString();
								break;
							}
						}
					}
					if (StringUtils.isNotBlank(codeAlias)) {
						for (int i = 0; i < labelDataInfo.size(); i++) {
							Map<String, Object> temp = labelDataInfo.get(i);
							if (temp.get("COLUMN_NAME").equals(codeAlias)) {
								codeAlias = temp.get("DATA_ITEMS_NAME").toString();
								break;
							}
						}
					}
					if (!numAlias.isEmpty() && jsonObject.has(numAlias)) {
	                    itemNum=jsonObject.getString(numAlias);
	                }
					if (!codeAlias.isEmpty() && jsonObject.has(codeAlias)) {
	                    itemCode=jsonObject.getString(codeAlias);
                    }
				}
			}
			PrintLog printLog = new PrintLog();
			printLog.setDataAuth(dataAuth);
			printLog.setCreateUser(userId);
			printLog.setId(id);
			printLog.setDeptId(deptId);
			printLog.setCreateTime(DateKit.currentTime());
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
				coItemSnLog.setDeptId(deptId);
//				coItemSnLog.setId(IdKit.randomUUID().replaceAll("-", ""));
				coItemSnLog.setId(id);
				coItemSnLog.setItemSn(itemSn);
				if(!StringUtils.isBlank(itemNum)) {
					BigDecimal tempNum = new BigDecimal(itemNum);
					coItemSnLog.setItemQty(tempNum);
				}

				coItemSnLog.setEmpName(user.getName()+"("+user.getLoginName()+")");
//				coItemSnLog.setOperateType(addType);
				if("1".equals(addType)) {
					coItemSnLog.setOperateType("条码重打");
				}else if("2".equals(addType)) {
					coItemSnLog.setOperateType("拆分打印");
				}else if("3".equals(addType)) {
					coItemSnLog.setOperateType("自定义打印");
				}else if ("4".equals(addType)){
					coItemSnLog.setOperateType("清单打印");
				}else{
					coItemSnLog.setOperateType(addType);
				}
				coItemSnLog.setItemCode(itemCode);
				daoSupport.insert(coItemSnLog);
			}
			labelMap.put("code", "200");
			return labelMap;
		} catch (Exception e) {
			// TODO: handle exception
			log.error("条码打印失败"+SyncBase.printError(e));
			labelMap.put("code", "500");
			return labelMap;
		}
    	
    }
    public static void main(String[] args) {
		String str = "150/Psc";
		System.out.println(str.substring(0, str.indexOf("/")));
				
	}
}
