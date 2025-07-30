
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: AjaxGetErrorInfoImpl
 * @Description: 品质检验单--不良处理
 * @author wangxiang
 * @date 2022-11-15 19:15:43
 */
public class AjaxGetErrorInfoImpl implements FuncService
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
		//检验单ID
		String docId = jsonObject.optString("docId");
		//物料\产品 SN
		String itemSn = jsonObject.optString("itemSn");
		//检验阶别
		String testStep = jsonObject.optString("testStep");
		
    	String dataAuth = userPrincipal.getDataAuth();
		Map<String, Object> map = new HashMap<String, Object>();

    	try {
			Map<String, Object> exeMap = InspectionDao.getToExamine(docNo, dataAuth,testStep);
			if (null != exeMap && exeMap.size() > 0) {
				if (exeMap.get("PRICESS_MODE") == null ) {
					Map<String, Object> defMap = InspectionDao.getToExamineBystep(testStep, dataAuth);
					if (null != defMap && defMap.size() > 0) {
						// 没有取到默认的方式
						if (defMap.get("PRICESS_MODE") == null) {
							map.put("handleRes", "getErr");
							map.put("msg","未找到默认替换方式");
						} else {
							map.put("handleType", (String) defMap.get("PRICESS_MODE"));
							map.put("handleRes", "getSucc");
						}
					}
				} else {
					map.put("handleType", (String) exeMap.get("PRICESS_MODE"));
					map.put("handleRes", "getSucc");
				}
				List<Map<String, Object>> errList = null;
				if (map.get("handleRes").equals("getSucc")) {
					 errList = InspectionDao.getInsItemInfoByNo(docId,itemSn, dataAuth);
					 if (errList!=null && errList.size() > 0) {
						for (int i = 0; i < errList.size(); i++) {
							Map<String, Object> errorMap = InspectionDao.getErrorInfo(StrKit.toString(errList.get(i).get("ID")), dataAuth);
							errList.get(i).put("ERROR_CODE", errorMap.get("ERROR_CODE"));
							errList.get(i).put("ERROR_NAME", errorMap.get("ERROR_NAME"));
							errList.get(i).put("LEVEL_VALUE", errorMap.get("ERROR_LEVEL"));
						}
					}
					 errList = MapKeyToUpperCase.upperCaseMapList(errList);
					 map.put("errList",errList);
				}
				map.put("handleList", ServiceFacade.getDaoSupport().convertMapKey(
						InspectionDao.getToExamineBystepValue(testStep, dataAuth), MapKeyCaseType.UPPER));
				return (T) Result.success(map);
			}else {
				return (T) Result.fail("未找到默认替换方式");
			}
    		
		} catch (Exception e) {
			return (T) Result.fail("获取不良数据失败"+e.getMessage());
		}
	}
}
