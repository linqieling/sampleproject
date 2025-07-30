package moredev.providerinfo.controller;

import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

@RestController
@RequestMapping("/webmvc/api/providerInfo")
public class ProviderInfoController {
	private static final Logger LOGGER = LoggerFactory.getLogger(ProviderInfoController.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@PostMapping("/search")
	@ResponseBody
	public Response search() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		
		Integer pageNum = Integer.valueOf(data.optString("pageNum"))-1;
		Integer pageSize = Integer.valueOf(data.optString("pageSize"));
		String briefType = data.optString("briefType");
		String briefSearchText = data.optString("briefSearchText");
		IWrapper<CoSupplier> queryWrapper = WrapperBuilder.create(CoSupplier.class);
		if (StrKit.isNotBlank(briefType) && StrKit.equals(briefType, "neq")) {
			queryWrapper.neq(CoSupplier::getSupplierShortname, briefSearchText);
			queryWrapper.or().isNull(CoSupplier::getSupplierShortname);
		}
		PagingResult<CoSupplier> providerList = daoSupport.pageForBeanList(Pager.byPage(pageNum, pageSize), queryWrapper);
		Map<String,Object> map = MapKit.newHashMap();
		map.put("providerList", providerList);
		return Result.success("success",map);
	}
	@PostMapping("/update")
	@ResponseBody
	public Response update() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String providerName = data.optString("providerName");
		int len = providerName.getBytes().length;
		if (len > 100) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("供应商名称字节长度超过100","default_module"));
		}
		if(len==0) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("供应商名称不能为空","default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("修改成功","default_module"));
	}
}
