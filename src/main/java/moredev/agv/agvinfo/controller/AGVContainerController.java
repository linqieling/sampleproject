package moredev.agv.agvinfo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

/**
 * AGV 控制器
 * @author SunShine
 *
 */
@RequestMapping("/webmvc/agvcontainer") //api/
public class AGVContainerController 
{
	private static final Logger logger = LoggerFactory.getLogger(AGVContainerController.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 获取物料编码和物料名称
	 * 
	 * @param map
	 * @return
	 */
	@PostMapping("/getMaterialInfo")
	@ResponseBody
	public Object getMaterialInfo(@RequestBody Map map)
	{
		logger.info("AGVContainerController,getWorkOrderConfigList方法，参数对象:{}", map.toString());
//		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String code = String.valueOf(map.get("code"));
	
//		String dataAuth = userPrincipal.getDataAuth();
		Map paramMap = new HashMap();
		paramMap.put("dataAuth", "FA174AFF136D496A87B65443D22357E3");
		List<Map<String, Object>> resList = null;
		try
		{
			String sql = " select T.ITEM_SPEC from T_CO_ITEM t where t.data_auth = :dataAuth";
			if (StringUtils.isNotBlank(code) && !("null").equals(code))
			{
				sql += " and T.ITEM_CODE =:code";
				paramMap.put("code", code);
			}
			resList = daoSupport.queryForMapList(sql, paramMap);
			if (null == resList || resList.size() == 0)
			{
				return Result.success("查询成功!", resList);
			}
		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error(e.getMessage());
			return Result.fail("查询失败!");
		}
		return Result.success(resList);
	}
}
