package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
/**
 * 
 * @ClassName: AddItemInfoIns
 * @Description: 添加检验项目
 * @author yy
 * @date 2022-12-28 14:29:23
 */
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectMidItemInfo;
public class AddItemInfoInsNew implements FuncService{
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
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String docNo = jsonObject.optString("docNo","");//检验单号
		String docId = jsonObject.optString("docId", "");//id
		String testItemSn = jsonObject.optString("testItemSn", "");//检验项目SN
		String testItemType = jsonObject.optString("testItemType", "");//检验项目SN
		String userId =  context.getUserPrincipal().getUserId();
		String userName =  context.getUserPrincipal().getLoginName();
		String[] testItemSns = new String[] {};
		String[] testItemTypes = new String[] {};
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		Map<String, Object> map = new HashMap<String, Object>();
		try {	
			testItemSns = testItemSn.split(",");
			testItemTypes = testItemType.split(",");
			for (int i = 0; i < testItemSns.length; i++) {
				int count = InspectionDao.checkMidItemInfo(docId, dataAuth, testItemSns[i]);
				if (count>0) {
					continue;
				} 
				testItemTypes[i] = StrKit.toString(InspectionDao.getCodeByValueDict("TEST_ITEM_TYPE", testItemTypes[i]).get(0).get("CODE"));
				count = InspectionDao.checkSchemeInfo(
						docId, dataAuth, testItemTypes[i]);
				if(count<1) {
					count=InspectionDao.checkSampleType(docNo, dataAuth, testItemTypes[i]);
					if(count<1) {
						return (T) Result.fail("检验项目类型设置不存在该检验类型");
					}
		
					Map<String, Object> typeMap = InspectionDao.getInsPectByDocNo(docNo, dataAuth);
					String res=	InspectionDao.addSampleType(typeMap.get("TEST_STEP").toString(), StrKit.toString(typeMap.get("SEND_DEPT")),
							typeMap.get("ITEM_CODE").toString(),userName, dataAuth, "2", 
							"",
									"",
							docNo, typeMap.get("SEND_QTY").toString(),typeMap.get("INSEPCT_GRADE").toString(), 
							testItemTypes[i],typeMap.get("TYPE_SETTING_ID").toString(),
							"",typeMap.get("ITEM_CODE").toString());
					if(!res.equals("OK")) {
						transactionManager.rollback(transactionStatus);
						return (T) Result.fail("检验项目类型新增失败");
					}
				}
					Map<String, Object> itemMap = new HashMap<String, Object>();
					itemMap = InspectionDao.getQmTestItem(testItemSns[i], dataAuth);
					QmInspectMidItemInfo inspectMidItemInfo = new QmInspectMidItemInfo();
					inspectMidItemInfo.setId(IdKit.fastSimpleUUID());
					inspectMidItemInfo.setDataAuth(dataAuth);
					inspectMidItemInfo.setDeptId(dataAuth);
					inspectMidItemInfo.setCreateUser(userId);
					inspectMidItemInfo.setDocId(docId);
					inspectMidItemInfo.setCreateTime(DateKit.currentTime());
					inspectMidItemInfo.setMaxValue(StrKit.toString(itemMap.get("MAX_VALUE")));
					if (!StrKit.toString(itemMap.get("MIN_VALUE")).equals("")) {
						inspectMidItemInfo.setMinValue(new BigDecimal(StrKit.toString(itemMap.get("MIN_VALUE"))));
					}
					inspectMidItemInfo.setTestContent(StrKit.toString(itemMap.get("TEST_CONTENT")));
					inspectMidItemInfo.setTestDevice(StrKit.toString(itemMap.get("TEST_DEVICE_TYPE")));
					inspectMidItemInfo.setTestItemSn(StrKit.toString(itemMap.get("TEST_ITEM_SN")));
					inspectMidItemInfo.setTestItemName(StrKit.toString(itemMap.get("TEST_ITEM_NAME")));
					inspectMidItemInfo.setTestItemType(StrKit.toString(itemMap.get("TEST_ITEM_TYPE")));
					if (StrKit.toString(itemMap.get("TEST_ORDER")).equals("") && StrKit.toString(itemMap.get("TEST_ORDER"))!="null") {
						String testOrderString = StrKit.toString(itemMap.get("TEST_ORDER"));
						if(!testOrderString.equals("")) {
							inspectMidItemInfo.setTestOrder(new BigDecimal(StrKit.toString(itemMap.get("TEST_ORDER"))));
						}
						
					}
					inspectMidItemInfo.setTestRange(StrKit.toString(itemMap.get("TEST_RANGE")));
					inspectMidItemInfo.setTestUnit(StrKit.toString(itemMap.get("TEST_UNIT")));
					inspectMidItemInfo.setTestWay(StrKit.toString(itemMap.get("TEST_WAY")));
					InspectionDao.addInsMidItem(inspectMidItemInfo);
			}
			
			List<Map<String, Object>> schemeList = InspectionDao.getSchemeInfoNew(docId, dataAuth);
			map.put("schemeList", schemeList);
		} catch (Exception e) {
			//事务回滚
			e.printStackTrace();
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("添加项目失败", "default_module"));
		}
		return (T) Result.success(map);
	}
}
