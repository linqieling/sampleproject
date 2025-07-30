package moredev.productionctrl.technology.productconfiguration.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.constants.MCConstants;

import cn.hutool.http.HttpUtil;
import moredev.productionctrl.technology.productconfiguration.dao.ProductAttributeDao;
import moredev.productionctrl.technology.productconfiguration.model.entity.CoModelInfo;

@Service
public class ProductAttributeService {
	private ProductAttributeDao productAttributeDao = new ProductAttributeDao();
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	public Map<String,Object> checkModelCode(JSONObject data,UserPrincipal userPrincipal){
		Map<String,Object> map = new HashMap<String, Object>();
		String modelId = null;
		if(StrKit.isNotBlank(data.optJSONArray("modelId")) && data.optJSONArray("modelId").length()>0) {
			modelId = data.optJSONArray("modelId").get(0).toString();
		}
		String isDefault = data.optString("isDefault");
		boolean flag = false;
		List<Map<String,Object>> productAttributeList = productAttributeDao.getProductAttribute(modelId);
		if(StrKit.isNotBlank(productAttributeList) &&productAttributeList.size()>0) {
			map.put("isOnly", false);
		}else {
			map.put("isOnly", true);
		}
		if(isDefault.equals("Y")) {
			List<CoModelInfo> beanList = productAttributeDao.getProductAttributeHasDefault(modelId);
			if(StrKit.isNotBlank(beanList) && beanList.size()>0) {
				flag = true;
			}
		}
		map.put("isHasDefault", flag);
		return map;
	}
	
	public void updateProductAttributeHasDefault(String modelId) {
		productAttributeDao.updateProductAttributeHasDefault(modelId);
	}
	
	public  List<Object> getToolingInfo(JSONObject data,UserPrincipal userPrincipal){
		Map map = new HashMap();
		map.put("dataAuth", userPrincipal.getDataAuth());
		String dataStr = HttpUtil.post(MCConstants.APP_PATH+"http/interface/stockManagement/GetToolingInfoDropDownData",map);
		JSONArray result = new JSONArray(dataStr);
		 List<Object> resultList = new ArrayList<Object>();
		if(StrKit.isNotBlank(result) && result.length()>0) {
			resultList = result.toList();
		}
		return resultList;
	}
	
}
