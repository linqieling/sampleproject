
package moredev.qmsinfo.qualityrestriction.modelview.component;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @ClassName: GetDocStatusInfoImpl
 * @Description: 检验单状态获取
 * @author wangxiang
 * @date 2022-11-21 19:13:10
 */
public class GetDocStatusInfoImpl implements FuncService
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
		//检验单id
		String id = jsonObject.optString("id");
		//操作类型
		String operType = jsonObject.optString("operType");
		
		QmInspectInfo inspectInfo = InspectionDao.queryCurrentInspectInfoById(id);

		if(inspectInfo == null ) {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("未获取到检验单数据", "default_module"));
		}
		
		//单据状态
		String status = inspectInfo.getStatus();
		//检验结果
		String testResult = inspectInfo.getTestResult();
		//评审结果
		String reviewResult = inspectInfo.getReviewResult();
		
		if("error".equals(operType)) {
			//不良处理 需要满足  已审核且Ok  或者  已审核  NG  部分接收
			if(  "5".equals(status) && ( "1".equals(testResult) || "2".equals(reviewResult)  ) ) {
				return (T) Result.success("OK");
			}else {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("已审核且合格或评审结果为让步接收或部分接收的不良品才可不良处理", "default_module"));
			}
		}else if("editor".equals(operType)) {
			if(  "2".equals(status)||"3".equals(status)|| "4".equals(status) )  {
				return (T) Result.success("OK");
			}else {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("只能检验处理送检完成、检验中、检验完成的检验单", "default_module"));
			}
		}
		return null;
	}
}
