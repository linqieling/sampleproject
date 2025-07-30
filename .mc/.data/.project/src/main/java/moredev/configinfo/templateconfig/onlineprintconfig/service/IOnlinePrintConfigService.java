package moredev.configinfo.templateconfig.onlineprintconfig.service;

import java.util.Map;

import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.result.Response;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.BaseService;


public interface IOnlinePrintConfigService extends BaseService {
	
   void compareParam(InsertForm InsertForm,UserPrincipal userPrincipal);
   void compareParam(UpdateForm updateForm,UserPrincipal userPrincipal);

   Response getPringUrl(Map<String, Object> map);
   
}
