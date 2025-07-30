
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.foundation.CommonMethod;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: VerifyRecheckControl
 * @Description: 校验复检——出入库管控是否开启
 * @author wangxiang
 * @date 2022-11-07 17:51:49
 */
public class VerifyRecheckControlImpl  implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		try {
			String jsonStr = context.getRequestPostData(request);
			if (StrKit.isBlank(jsonStr)) {
				return (T) Result.fail("校验复检参数不得为空");
			}
			Map<String,Object> parms =	JsonKit.jsonToMap(jsonStr, String.class, Object.class);
			
			String docType = (String) parms.getOrDefault("docType", "");
			String dataId =  (String) parms.getOrDefault("dataId", "");
			String docNo =  (String) parms.getOrDefault("docNo", "");
			String dataAuth =  (String) parms.getOrDefault("dataAuth", "");
			
			if(docType.equals("3")) {
				List<Map<String, Object>> parList = CommonMethod.getParameterInfo("QM008", dataAuth);
				if(parList.size()>0) {
					String lValue = parList.get(0).get("VR_VALUE").toString();
					if(lValue.equals("1")) {
						List<Map<String, Object>> list = InspectionDao.getRecheckDetailByDocNo(docNo, dataAuth, dataId);
						for (Map<String, Object> map : list) {
							if(StrKit.isBlank(String.valueOf(map.get("OUT_TIME")))) {
//								reMap.put("MSG", modelAction.getText("该单据中有物料未进行复检出库操作"));
//								modelAction.setAjaxMap(reMap);
								return (T) Result.fail("该单据中有物料未进行复检出库操作");
							}
						}
					}
				}
				
			}
			
		}catch (Exception e) {
			// TODO: handle exception
		}
		return (T) Result.success("校验通过");
	}
}
