
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDoc;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDocItem;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IPQC检验完成
 * @author 李长斌
 * 2024-11-11
 */
public class IpqcCheckFinishImpl implements IHttpService<Object> {
	
	private static final Logger logger = LoggerFactory.getLogger(IpqcCheckFinishImpl.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String params = context.parseRequestBodyAsJson();
		HashMap<String, Object> paramsMap = new Gson().fromJson(params, new TypeToken<HashMap<String, Object>>() {
		}.getType());
		// 用户名
		String name = paramsMap.get("name").toString();
		// 语言
		String languageType = paramsMap.get("languageType").toString();
		// 组织机构
		String dataAuth = paramsMap.get("dataAuth").toString();
		String userId = paramsMap.get("userId").toString();
		//http://190.160.2.126:40018/n2base/webmvc/api/FAIInfo/examineProFAIInspection?
//		docId=fdadac00551e4507e053d102a0becbca&testResult=1&proSn=A2023060901

		// 单据ID=fdadac00551e4507e053d102a0becbca
		String docId = paramsMap.get("docId").toString();
		
		 MessageSource messageSource = ServiceFacade.getMessageSource();
		 
	        try {
	        	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	        	QmIpqcDoc ipqcDoc = daoSupport.find(docId,QmIpqcDoc.class);
	        	JSONObject jsonObject = new JSONObject(params); 
				JSONArray jsonArray = jsonObject.getJSONArray("insItems");
				List<QmIpqcDocItem> docItemList =new ArrayList<QmIpqcDocItem>();
				boolean flge=false;		
				List<String> testResultList =new ArrayList<String>();
				for (int i = 0; i < jsonArray.length(); i++) {
					
					JSONObject itemObject = jsonArray.getJSONObject(i);
					//检验项目ID
					String itemId=itemObject.optString("ID","");
					String testResult = itemObject.optString("TEST_RESULT","");
					String testItemId = itemObject.optString("TEST_ITEM_ID","");
					
					QmIpqcItem qmIpqcItem = daoSupport.find(testItemId,QmIpqcItem.class);
					String testRange = qmIpqcItem.getTestRange();
					String  actualValue = itemObject.optString("ACTUAL_VALUE","");
					//备注
					String  memo = itemObject.optString("REMARK","");
					if (StringUtils.isNotBlank(testResult) && !"null".equals(testResult)) {				
							if(StringUtils.isBlank(actualValue+"") || "null".equals(actualValue+"")) {
								if ( !StrKit.equals(testRange, "2")) {
								return Result.fail(ResponseCode.BAD_REQUEST.getCode(), "第" + (i+1) + "条数据中，请填写实际值！");
							}
						}
					}
					
					QmIpqcDocItem docItem = daoSupport.find(itemId,QmIpqcDocItem.class);
					if (docItem == null) {
						return Result.fail(ResponseCode.BAD_REQUEST.getCode(), "第" + (i+1) + "条数据中，无巡检单据检验项目数据！");
					}
					docItem.setRemark(memo);
					docItem.setActualValue(actualValue);
					docItem.setTestResult(testResult);
					docItemList.add(docItem);
				}
				for (int i = 0; i < jsonArray.length(); i++) {
					JSONObject itemObject = jsonArray.getJSONObject(i);
					String testResult = itemObject.optString("TEST_RESULT","");
					
					if (testResult == null) {
						flge =true;				
					}else {
						testResultList.add(testResult);
					}	
				}
				String status=""; 
				if (testResultList.size()>0) {
					//其中有一个空的情况下
					if (flge) {
						status="2";
					}else {
						Boolean  result=false;
						for (int i = 0; i < testResultList.size(); i++) {
							if (StrKit.equals(StrKit.toString(testResultList.get(i)),"2")) {	//1检验合格					
								result=true;
							}					
						}
						if (result) {
							ipqcDoc.setTestResult("2");
						}else {
							ipqcDoc.setTestResult("1");
						}
						status="3";
					}
					ipqcDoc.setCheckUser(userId);
					ipqcDoc.setCheckTime(DateKit.currentTime());
				}else {
					//先判断全是检验结果空的情况
					status="1";			
				}
				ipqcDoc.setStatus(status);
				editIpqcDocInfo(daoSupport,ipqcDoc);
				daoSupport.updateBatch(docItemList);
				
	            return Result.success(messageSource.getProText("IPQC保存成功", "default_module"));
	        } catch (Exception e) {
	        	logger.error("IPQC保存失败："+ this.getClass(),e);
	            return Result.fail(messageSource.getProText("IPQC保存失败", "default_module"));
	        }
	}
	
    /**
     * @Description:修改PM_IPQC巡检单据表信息 
     * @Author: lcb
     * @param docId
     * @param proSn
     * @param testResult
     * @param userId
     */
    public  void editIpqcDocInfo(DaoSupport daoSupport,QmIpqcDoc ipqcDoc) {
        try {
            daoSupport.update(ipqcDoc);
            
        } catch (Exception e) {
            logger.error("修改IPQC巡检单据表信息  结果错误：" + e);
        }
    }
}