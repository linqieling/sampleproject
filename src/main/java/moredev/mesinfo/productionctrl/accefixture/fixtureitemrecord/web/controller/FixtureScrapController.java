package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.log.BussLogger;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl.FixtureScrapyServiceImpl;


/**
 *
 * @author 杨林馀
 * 2023-05-18
 */
@RestController
@RequestMapping("/webmvc/api/fixture")
public class FixtureScrapController {
	/**
	* 测试请求
	* @return
	*/
//	@Override
//	public String exeFunc(ModelAction modelAction, ModelService modelService) {
//		// TODO Auto-generated method stub
//		HttpServletRequest request = modelAction.getRequest();
//		String type = request.getParameter("type");
//		String dataAuth = request.getParameter("dataAuth");
//		//Map<String, Object> map = null;
//		try {
//			String itemSn = request.getParameter("itemSn");
//			itemSn = "'" + itemSn + "'";
//			map = BussFixureItem.getFixureStockInfoBySn(itemSn, dataAuth);
//			CommMethod.mapToEscapeJs(map);
//			modelAction.setAjaxMap(map);
//		} catch (Exception e) {
//			// TODO: handle exception
//			BussLogger.productError(this.getClass(), e);
//		}
//		return modelAction.AJAX;
//	}
	
	@Autowired
	private FixtureScrapyServiceImpl serviceImpl; 
    
	
	@RequestMapping(value = "/queryFixture", method = RequestMethod.POST)
	@ResponseBody
	public Object queryFixture(HttpServletRequest request,@RequestBody Map<String, Object> map) {
		

		
		Map<String,Object> sourceMap = new HashMap<String, Object>();
		sourceMap = map;

		
		
		return serviceImpl.scrapQuery(request, sourceMap);
		
		

	}
	
	@RequestMapping(value = "/saveFixture", method = RequestMethod.POST)
	@ResponseBody
	public Object saveFixture(HttpServletRequest request,@RequestBody Map<String, Object> map) {
		
		

		return serviceImpl.scrapSave(request, map);

		
	}
}
