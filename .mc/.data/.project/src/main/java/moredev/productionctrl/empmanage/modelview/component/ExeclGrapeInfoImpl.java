
package moredev.productionctrl.empmanage.modelview.component;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.excel.ExportTableExcel;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName   导出
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月28日上午9:55:55
 */
public class ExeclGrapeInfoImpl  implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	EmpGrapeService empGrapeService=new EmpGrapeService();
	ExportTableExcel exportTableExcel=new ExportTableExcel();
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
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空", "default_module"));
		}
		UserPrincipal userPrincipal = context.getUserPrincipal();
		// 搜索条件 日期
		String searchDate = jsonObject.optString("serchDate");
		// 搜索条件 员工ID
		String searchEmpId =jsonObject.optString("searchEmpId");
		// 搜索条件 组织机构
		String searchDataAuth = jsonObject.optString("dataAuth");
		// 是否第一次加载，第一次加载默认当前登录用户所在组织机构
		try {
			String changeNum = "";
			if (searchDate.length() > 20 && StrKit.isNotBlank(searchDate)) {
				changeNum = searchEmpId;
				searchEmpId = searchDate;
				if (changeNum != null && changeNum != "" && changeNum.length() < 20) {
					searchDate = changeNum;
				} else {
					searchDate = "";
				}

			}
			if (searchEmpId.length() < 20 && StrKit.isNotBlank(searchEmpId)) {
				changeNum = searchDate;
				searchDate = searchEmpId;
				// if (changeNum!=null && changeNum!="" && changeNum.length()>20) {
				// 修改
				if (StrKit.isNotBlank(changeNum) && changeNum.length() > 20) {
					searchEmpId = changeNum;
				} else {
					searchEmpId = "";
				}
			}
			List<Map<String, Object>> list=empGrapeService.ExeclGrapeInfo(searchDate,searchEmpId,searchDataAuth,userPrincipal);
			//表头
			Map<String,String> mMap = new HashMap<String,String>();
			if (ServiceFacade.getDaoSupport().getDbType().getName().equals("oracle")){
				mMap.put("DATA_AUTH","组织机构");
				mMap.put("CHECK_DATE","考核月份");
				mMap.put("DEMP_NAME","部门");
				mMap.put("EMP_NAME","人员姓名");
				mMap.put("TOTAL_SCORE","当月分数");
			}else {
				mMap.put("data_auth","组织机构");
				mMap.put("check_date","考核月份");
				mMap.put("demp_name","部门");
				mMap.put("emp_name","人员姓名");
				mMap.put("total_score","当月分数");
			}
			exportTableExcel.exportExcel(context, "员工葡萄图.xls", mMap,(List)list);
		} catch (Exception e) {
			// TODO: handle exception
			return (T) Result.fail(
					ServiceFacade.getMessageSource().getProText("导出包装产品清单失败，失败原因为", "default_module") + e.getMessage());
		}		
		return null;
	}
}
