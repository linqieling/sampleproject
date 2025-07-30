
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.device.info.BussDeviceInfo;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
 * 
 * @ClassName: SaveMulitSampleDetailImpl
 * @Description: 品质检验编辑--保存/修改多样本检验项目
 * @author wangxiang
 * @date 2022-11-23 19:04:03
 */
public class SaveMulitSampleDetailImpl implements FuncService
{

    @Override
	public <T> T exeFunc(ModelRequestContext context) {

     	HttpServletRequest request = context.getRequest();
    	// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}
		
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		String deptId = userPrincipal.getDeptId();
		
		String docNo = jsonObject.optString("docNo");
		String itemCode = jsonObject.optString("itemCode");
		String subItemSn = jsonObject.optString("subItemSn");
		String planQty = jsonObject.optString("planQty");
		String delItemSn = jsonObject.optString("delItemSn");
		String delItemSubSn = jsonObject.optString("delItemSubSn");
		String autoFlag = jsonObject.optString("autoFlag");//自动审核
		String judgeMode = jsonObject.optString("judgeMode");//人工/系统 判定
		String mrbGenType = jsonObject.optString("mrbGenType");//MRB生成 人工/系统 判定
		String conDoc = jsonObject.optString("conDoc");//关联单号
		String prmemo = jsonObject.optString("prmemo");//备注
		JSONArray MulitSampleJson = jsonObject.optJSONArray("mulitSampleInfo");
    	
		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		Map<String, Object> retMap= new HashMap<String, Object>();
		boolean resFlag = false;
		List<Map<String, Object>> tagList1 = new ArrayList<Map<String,Object>>();
		
		
		try {
			InspectionDao.editInsSchemeNum("0", "0", docNo, dataAuth);
			String itemSn = request.getParameter("itemSn");
			String itemQty = request.getParameter("itemQty");
			String testQty = request.getParameter("testQty");
			String lossQty = request.getParameter("lossQty");
			String samplingQty = request.getParameter("samplingQty");
			String errorQty = request.getParameter("errorQty");
			List<Map<String,Object>> caIdLists = InspectionDao.getParameterInfo("QM004", dataAuth);
			//删除物料SN多余的检验项目信息
			InspectionDao.delInsItem(docNo, dataAuth,itemSn, "2");
			
			QmInspectItemInfo insItemInfo = new QmInspectItemInfo();
			insItemInfo.setDocId(docNo);
			insItemInfo.setDataAuth(dataAuth);
			insItemInfo.setDeptId(dataAuth);
			insItemInfo.setItemSubSn(subItemSn);
			for (int i = 0; i < MulitSampleJson.length(); i++) {
//				Map <String, Object> map = (Map<String, Object>) itemObj;
				JSONObject	json =	MulitSampleJson.getJSONObject(i);
				
				insItemInfo.setItemSn(StrKit.toString(json.get("itemSn")));
				insItemInfo.setTestItemType(StrKit.toString(json.get("itemType")));
				insItemInfo.setTestItemName(StrKit.toString(json.get("itemName")));
				insItemInfo.setTestRange(StrKit.toString(json.get("testRange")));
				insItemInfo.setTestUnit(checkStr(StrKit.toString(json.get("testUnit"))));
                insItemInfo.setMaxValue(StrKit.toString(json.get("maxVal")));
				insItemInfo.setMinValue(json.optBigDecimal("minVal", null));
                insItemInfo.setTestValue(StrKit.toString(json.get("actualVal")));
				insItemInfo.setTestResult(StrKit.toString(json.get("testResult")));
				insItemInfo.setErrorCode(StrKit.toString(json.get("errorCode")));
				if(StrKit.isNotBlank(StrKit.toString(json.get("errorCode")))) {
					Map<String, Object> typeMap = InspectionDao.getInsPectByDocNo(docNo, dataAuth);
					int count = InspectionDao.checkSchemeInfo(docNo, dataAuth, 
							json.get("itemType")==null||json.get("itemType").toString().equals("null") ?"":json.get("itemType").toString(),
							StrKit.toString(json.get("errorGrade")));
					
					if(count<1) {
						count=InspectionDao.checkSampleType(docNo, dataAuth, 
								StrKit.toString(json.get("itemType")),
								StrKit.toString(json.get("errorGrade")),
								typeMap.get("INSEPCT_GRADE").toString());
					if (count>0) { 
						String res="";
						if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) { 
							 
						}else {
//							res=	InspectionDao.addSampleType(typeMap.get("TEST_STEP").toString(), StrKit.isBlank(typeMap.get("SEND_DEPT"))?"":typeMap.get("SEND_DEPT").toString(),
//									typeMap.get("ITEM_CODE").toString(),modelAction.getUser().getLoginName(), dataAuth, "2", 
//									StrKit.isBlank(typeMap.get("CUST_CODE"))?"":typeMap.get("CUST_CODE").toString(),
//									StrKit.isBlank(typeMap.get("SUPPLIER_CODE"))?"":typeMap.get("SUPPLIER_CODE").toString(),
//									docNo, typeMap.get("SEND_QTY").toString(),typeMap.get("INSEPCT_GRADE").toString(), 
//									StrKit.toString(json.get("itemType")),typeMap.get("TYPE_SETTING_ID").toString(),
//									"", modelService);
							
							//添加检验项目类型
							res=	InspectionDao.addSampleType(typeMap.get("TEST_STEP").toString(), StrKit.isBlankIfStr(typeMap.get("SEND_DEPT"))?"":typeMap.get("SEND_DEPT").toString(),
									typeMap.get("ITEM_CODE").toString(),userPrincipal.getUserDetails().getLoginName(), dataAuth, "2", 
									StrKit.isBlankIfStr(typeMap.get("CUST_CODE"))?"":typeMap.get("CUST_CODE").toString(),
									StrKit.isBlankIfStr(typeMap.get("SUPPLIER_CODE"))?"":typeMap.get("SUPPLIER_CODE").toString(),
									docNo, typeMap.get("SEND_QTY").toString(),typeMap.get("INSEPCT_GRADE").toString(), 
									StrKit.toString(json.get("itemType")),typeMap.get("TYPE_SETTING_ID").toString(),
									"","");
						}
						if(!res.equals("OK")) {
//							retMap.put("result", "NG");
//							retMap.put("msg", modelAction.getText(res));
//								modelService.getConnection().rollback();
//							CommMethod.mapToEscapeJs(retMap);
//							modelAction.setAjaxMap(retMap);  
//							return modelAction.AJAX;
							
							return (T) Result.fail(res);
						}
						resFlag=true;
					}else {
//						retMap.put("msg", modelAction.getText("检验项目类型设置不存在该检验类型"));
//				    	retMap.put("rust", "error");
//				    	modelAction.setAjaxMap(retMap);
//				    	return modelAction.AJAX;
						
						return (T) Result.fail("检验项目类型设置不存在该检验类型");
					}
					}
				}
				insItemInfo.setErrorQty(json.optBigDecimal("errorQty", null));
				
				if (("1").equals(caIdLists.get(0).get("VR_VALUE"))&&StrKit.isNotBlank(json.get("testDevice"))) {
					Map<String, Object> dateMap = BussDeviceInfo.getExpireDate(StrKit.toString(json.get("testDevice")), dataAuth);
					if (null!=dateMap && dateMap.size()>0 && StrKit.isNotBlank(dateMap.get("EXPIRE_DATE"))) {
						if(DateKit.currentTime().after(DateKit.parse(dateMap.get("EXPIRE_DATE").toString(),"yyyy-MM-dd HH:mm:ss"))) {
//					    	retMap.put("msg", modelAction.getText("设备有效期小于当前时间"));
//					    	retMap.put("rust", "error");
//					    	modelAction.setAjaxMap(retMap);
//					    	return modelAction.AJAX;
					    	return (T) Result.fail("设备有效期小于当前时间");
					    }	 
					}
				}
				insItemInfo.setTestItemSn(StrKit.toString(json.get("testItemSn")));
				insItemInfo.setTestDevice(StrKit.toString(json.get("testDevice")));
				insItemInfo.setTestWay(StrKit.toString(json.get("testWay")));
				insItemInfo.setTestContent(StrKit.toString(json.get("testContent")));
				insItemInfo.setTestTime(DateKit.currentTime());
				insItemInfo.setTestUser(userId);
				insItemInfo.setTestOrder(json.getBigDecimal("testOrder"));
				insItemInfo.setMemo(StrKit.toString(json.get("memo")));
				
				if ( InspectionDao.checkSampleSnbyTestSn(StrKit.toString(json.get("testItemSn")),docNo,dataAuth
								,subItemSn)>0) {
					insItemInfo.setId(StrKit.toString(json.get("id")));
					insItemInfo.setEditUser(userId);
					insItemInfo.setEditTime(DateKit.currentTime());
					InspectionDao.editItemInfos(insItemInfo,subItemSn);
				}else {
					insItemInfo.setCreateUser(userId);
					insItemInfo.setCreateTime(DateKit.currentTime());
					insItemInfo.setId(IdKit.fastSimpleUUID());
					InspectionDao.addInsItem(insItemInfo);
				}
                // 2021.5.13  yy 一条检验项目就算1
				BussDeviceInfo.editUsedTimesBySn("1", dataAuth, StrKit.toString(json.get("testDevice")));
			}
			QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
			insParentInfo.setDataAuth(dataAuth);
			insParentInfo.setItemSn(itemSn);
			insParentInfo.setDocId(docNo);
			insParentInfo.setDeptId(dataAuth);
			insParentInfo.setEditTime(DateKit.currentTime());
			insParentInfo.setEditUser(userId);	
			insParentInfo.setItemQty(NumberKit.toBigDecimal(itemQty));
			insParentInfo.setLossQty(NumberKit.toBigDecimal(lossQty));				
			insParentInfo.setTestQty(NumberKit.toBigDecimal(testQty));
			insParentInfo.setSamplingQty(NumberKit.toBigDecimal(samplingQty));
			insParentInfo.setTestStatus("1");
			insParentInfo.setTestTime(DateKit.currentTime());
			insParentInfo.setTestUser(userId);
			Map<String, Object> errorQtyMap =  InspectionDao.getSumErrorQty(itemSn, docNo, dataAuth);
			insParentInfo.setTestResult(errorQtyMap.get("ERROR_QTY")==null||Double.valueOf(errorQtyMap.get("ERROR_QTY").toString())==0.0?"1":"2");
			//insParentInfo.setErrorQty(StrKit.isBlank(errorQtyMap.get("ERROR_QTY"))?null:StrKit.toDouble(errorQtyMap.get("ERROR_QTY")));
			insParentInfo.setErrorQty(errorQtyMap.get("ERROR_QTY")==null?null:NumberKit.toBigDecimal(errorQtyMap.get("ERROR_QTY").toString()));
			insParentInfo.setMemo(prmemo);
			InspectionDao.editInsParent(insParentInfo);
			//InspectionDao.editStockInfo(docNo, dataAuth);
			//调整品质抽样信息
			Map<String, Object> resMap = InspectionDao.editInsSchemeInfo(docNo, dataAuth, 
					itemSn, itemQty, itemCode,planQty,autoFlag,judgeMode,mrbGenType,request,conDoc,userId);
			
			List<Map<String, Object>> parentList = InspectionDao.getParentInfo(docNo, dataAuth,null,null);
			retMap.put("parentList", parentList);
			retMap.put("chekList", resMap.get("list"));
			retMap.put("maxErrorQty", resMap.get("maxErrorQty"));
			retMap.put("maxTestQty", resMap.get("maxTestQty"));
			retMap.put("rust", "success");
			retMap.put("result", resMap.get("result"));
			Map<String, String> msMap = new HashMap<String, String>();
			if (resMap.get("result").equals("OK")) {
				retMap.put("msg", "保存成功,已审核");
			}else if(resMap.get("result").equals("OKO")) {
				retMap.put("msg", "保存成功");
			}else {
//				modelService.getConnection().rollback();
			}
			if (resFlag) {
				tagList1 = InspectionDao.getSchemeInfo(docNo, dataAuth);
			}
			retMap.put("tagList",tagList1);
			retMap.put("msMap",msMap);
		} catch (Exception e) {
			
			return (T) Result.fail(e.getMessage());
		}
		
		 return (T) Result.success(retMap);
	}
    
	public String checkStr(String str) {
		if (StrKit.isBlank(str) || "null".equals(str)) {
			return "";
		}
		return str;
	}
}
