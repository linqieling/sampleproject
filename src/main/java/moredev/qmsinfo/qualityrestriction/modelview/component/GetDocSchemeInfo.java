
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: GetDocSchemeInfo
 * @Description: 品质检验编辑--获取检验单抽样方案项目类型信息
 * @author wangxiang
 * @date 2022-11-07 18:20:53
 */
public class GetDocSchemeInfo implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		HttpServletRequest request = context.getRequest();
		String dataAuth = request.getParameter("dataAuth");
		if (StrKit.isBlank(dataAuth)) {
			dataAuth = context.getUserPrincipal().getDataAuth();
		}
		String docNo = request.getParameter("docNo");
		try {
			
			List<Map<String, Object>> result = InspectionDao.getSchemeInfoNew(docNo, dataAuth);
			
			return (T) Result.success("获取检验单抽样方案项目类型信息成功",result);
			
		} catch (Exception e) {
			
			return (T) Result.fail(e.getMessage());
		}
	}
}
