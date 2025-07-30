
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @ClassName: GetItemInfoInsImpl a3f221cf93104f5481f263b597afee17
 * @Description: 品质检验编辑--物料SN回车事件-获取检测项目信息
 * @author wangxiang
 * @date 2022-11-23 14:07:27
 */
public class GetItemInfoInsImpl implements FuncService
{

    @Override
	public <T> T exeFunc(ModelRequestContext context) {
HttpServletRequest request = context.getRequest();
    	
    	UserPrincipal  userPrincipal = context.getUserPrincipal();
		// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}
    	//检验单号
		String docNo = jsonObject.optString("docNo");
		//检验单号关联ID
		String docId = jsonObject.optString("docId");
		//检验阶别
		String testStep = jsonObject.optString("testStep");
		//物料SN
		String itemSn = jsonObject.optString("itemSn");
		
		//判断是否查看页面
		String isDetail = jsonObject.optString("isDetail", "N");//查看页面  Y
		QmInspectInfo inspectInfo = ServiceFacade.getDaoSupport().find(docId, QmInspectInfo.class);
		String dataAuth = inspectInfo.getDataAuth();
		Map<String, Object> reMap = new HashMap<String, Object>(); 
		try {
			//判断SN 是否在母本中
			int count = InspectionDao.selItemSnByNo(docId, dataAuth, itemSn);
			if (count<1) {
				return (T) Result.fail("物料SN不在母本中");
			}
			
			//IQC抽样验证(查看页面不做抽样校验)
			if("1".equals(testStep) && "N".equals(isDetail)) {
				//是否抽样
				count = InspectionDao.checkSampleFlag(dataAuth);
				if (count > 0) {
					count = InspectionDao.checkItemSnSampleFlag(docId, dataAuth, itemSn);
					if (count == 0) {
						return (T) Result.fail("物料SN未抽样");
					}
				}	
			}
			
			//如果为FQC需要校验该检验单方案配置的回流工序是否在该SN的工艺流程里 。若方案存在关联产品，则只能关联产品进行检验 2022.11.07 yy
			if(testStep.equals("2")) {
				//校验检验配置回流工序是否存在于产品工艺流程工序
				int checkCount = InspectionDao.checkFqcConfigGroup(docNo, dataAuth, itemSn);
				if (checkCount == 0) {
						return (T) Result.fail("该检验配置回流工序不存在当前产品工艺流程中");
				}
				//是否维护关联产品
				checkCount = InspectionDao.checkFqcConfigProExist(docNo, dataAuth);
				//存在关联产品
				if (checkCount > 0) {
					//当前检验产品是否属于检验配置的关联产品
					checkCount = InspectionDao.checkFqcConfigPro(docNo, dataAuth, itemSn);
					if (checkCount == 0) {
						return (T) Result.fail("输入的SN非当前检验配置关联产品");
					}
				}
			}
			
			//获取检验项目结果表信息
			List<Map<String, Object>> list = InspectionDao.getInsItemInfo(docId, dataAuth, itemSn,null);	
			if(list==null||list.isEmpty()) {
				// 获取检验项目中间表信息
				list=InspectionDao.getMidItemInfo(docId, dataAuth);
			}else {
				for (int i = 0; i < list.size(); i++) {
					Map<String, Object> insMap = InspectionDao.getErrorInfo(StrKit.toString(list.get(i).get("id")), dataAuth);
					String errorCode = StrKit.toString(insMap.get("ERROR_CODE"));
					String errorName = StrKit.toString(insMap.get("ERROR_NAME"));
					String errorGrade = StrKit.toString(insMap.get("ERROR_GRADE"));
					String errorCodeNum = StrKit.toString(list.get(i).get("ERROR_CODE_NUM_LIST"));
					list.get(i).put("ERROR_CODE", errorCode);
					list.get(i).put("ERROR_NAME", errorName);
					list.get(i).put("ERROR_LEVEL", errorGrade);
					// 2024年4月22日 ztf 回显badErrorList 
					list.get(i).put("ERROR_CODE_NUM_LIST", errorCodeNum);
					ArrayList<Map<String, Object>> badErrorList = new ArrayList<>();
					List<String> errorCodeList = StrKit.splitTrim(errorCode, ",");
					List<String> errorNameList = StrKit.splitTrim(errorName, ",");
					List<String> errorGradeList = StrKit.splitTrim(errorGrade, ",");
					List<String> errorCodeNumList = StrKit.splitTrim(errorCodeNum, ",");
					if (CollKit.isEmpty(errorCodeList)) {
						continue;
					}
					for (int j = 0; j < errorCodeList.size(); j++) {
						HashMap<String, Object> errorItem = new HashMap<>();
						errorItem.put("errorCode", errorCodeList.get(j));
						errorItem.put("errorName", errorNameList.get(j));
						errorItem.put("errorGrade", errorGradeList.get(j));
						errorItem.put("errorLevel", errorGradeList.get(j));
						errorItem.put("num", errorCodeNumList.get(j));
						badErrorList.add(errorItem);
					}
					list.get(i).put("BAD_ERROR_LIST", badErrorList);
				}
			}
			//获取母本信息
			List<Map<String, Object>> preList = InspectionDao.getParentInfo(docId, dataAuth, itemSn, null);
			Map<String, Object> map = new HashMap<String, Object>();
			if (null!=preList && preList.size()>0) {
				map = preList.get(0);
			}
			
			reMap.put("insItem", list);
			reMap.put("parentInfo",map);
			return (T) Result.success(reMap);
		} catch (Exception e) {
			return (T) Result.fail( "获取数据失败"+e.getMessage());
		}	
    	
	}
}
