package moredev.test01.code.web.controller;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.test01.code.service.PoInfoPocService;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年8月30日 下午5:58:21
 */
@RestController
@RequestMapping("/webmvc/api/poinfoPoc")
public class PoInfoPocController {
	@Autowired
	private PoInfoPocService poInfoPocService;

	@PostMapping("/planRelease")
	@ResponseBody
	public Response planRelease() {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
			JSONObject jo = new JSONObject(requestPostData);
			JSONArray detail = jo.getJSONArray("detail");
			String id = jo.optString("id");
			PurchaseOrder purchaseOrder = poInfoPocService.find(id);
			for (Object tmpJo : detail) {
				JSONObject jObject = (JSONObject) tmpJo;
				jObject.put("itemCodeId", jObject.getJSONArray("itemCodeId").getString(0));
			}
			List<PurchaseOrderDetail> purchaseOrderDetails = JsonKit.parseJsonI18n(detail.toString(),
					PurchaseOrderDetail.class);
			poInfoPocService.validateReadyNumDt(purchaseOrderDetails);
			poInfoPocService.addReceiveDocInfoDt(purchaseOrderDetails, purchaseOrder, userPrincipal);
			daoSupport.updateBatch(purchaseOrderDetails, true);
		} catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST, e.toString());
		}

		return Result.success();
	}

}

