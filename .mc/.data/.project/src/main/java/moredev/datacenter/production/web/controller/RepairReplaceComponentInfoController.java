package moredev.datacenter.production.web.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import moredev.datacenter.production.dao.RepairReplaceComponentInfoDao;

/**  
* @ClassName: RepairReplaceComponentInfoController  
* @Description:维修替换组件报表
* @author chs
* @date 2023年3月15日  
*    
*/  

@RestController()
@RequestMapping("/webmvc/api/repair")
public class RepairReplaceComponentInfoController {
	
	
	/**  
	* @Description: 获取维修替换组件报表子表数据
	* @param @param reqMap
	* @param @return    参数  
	* @return Object    返回类型  
	* @author chs
	* @date 2023年3月15日 
	*/  
	@PostMapping("/getRepairReplaceComponentInfo")
	@ResponseBody
	public Object getRepairReplaceComponentInfo(@RequestBody Map<String,Object> reqMap) {	
		PagingResult<Map<String,Object>> qList = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dataAuth = StrKit.isEmptyIfStr(reqMap.get("dataAuth")) ? "":reqMap.get("dataAuth").toString();
			String proNo = StrKit.isEmptyIfStr(reqMap.get("proSn")) ? "":reqMap.get("proSn").toString();
			int page = (int) reqMap.get("page");
			int pageSize = (int) reqMap.get("pageSize");
			Pager pager = Pager.byPage(page, pageSize);
			RepairReplaceComponentInfoDao componentInfoDao = new RepairReplaceComponentInfoDao();
			qList = componentInfoDao.getQlist(dataAuth, proNo, userPrincipal, pager);
		}catch(Exception e) {
			
			return Result.fail("查询失败");
		}
		return Result.success(qList);
	}
}
