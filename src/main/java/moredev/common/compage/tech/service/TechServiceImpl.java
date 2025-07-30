package moredev.common.compage.tech.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;

@Service
public class TechServiceImpl extends BaseServiceImpl<CoTechnics> implements ITechService {

	@Override
	public Map<String, Object> getTechPhotoInit(String id) {
		// TODO Auto-generated method stub
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		String fullPath = context.getRequest().getScheme() + "://" + context.getRequest().getServerName() + ":"
				+ context.getRequest().getServerPort();
		Map<String, Object> resMap = new HashMap<String, Object>();
		if (StrKit.isNotBlank(id)) {
			CoTechnics technics = ServiceFacade.getDaoSupport().find(id, CoTechnics.class);
			if (null != technics) {
				fullPath = fullPath + "/";
				String photoUrl = technics.getTechnicsImg() != null ? technics.getTechnicsImg() : "";
				photoUrl = ServiceFacade.getStorageService().getOpenFileUrl(photoUrl);
				resMap.put("TECHNICS_IMG", fullPath + photoUrl);
			}
		}
		return resMap;
	}

}
