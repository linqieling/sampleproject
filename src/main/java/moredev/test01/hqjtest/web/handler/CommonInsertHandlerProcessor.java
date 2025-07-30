package moredev.test01.hqjtest.web.handler;

import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.test01.hqjtest.model.entity.CoInterceptConfig;

public class CommonInsertHandlerProcessor {
	
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		StackTraceElement[] stackTrace = (new Throwable()).getStackTrace();
		String areaCode = Class.forName(stackTrace[1].getClassName()).getAnnotation(DynamicInsertHandler.class).areaCode();
		String pageCode = Class.forName(stackTrace[1].getClassName()).getAnnotation(DynamicInsertHandler.class).pageCode();
		List<CoInterceptConfig> coInterceptConfigList = getCoInterceptConfigList(areaCode,pageCode);
		if(null != coInterceptConfigList && coInterceptConfigList.size() >0) {
			for (int i = 0; i < coInterceptConfigList.size(); i++) {
				CoInterceptConfig coInterceptConfig = coInterceptConfigList.get(i);
				CommonInsertHandlerValidateAdapter cihva = (CommonInsertHandlerValidateAdapter) Class.forName(coInterceptConfig.getClassPath()).newInstance();
				cihva.execute(context, formList, domainList);
			}
		}
	}
	
	private List<CoInterceptConfig> getCoInterceptConfigList(String areaCode,String pageCode) {
		IWrapper<CoInterceptConfig> create = WrapperBuilder.create(CoInterceptConfig.class);
		create.eq(CoInterceptConfig::getPageCode, pageCode).eq(CoInterceptConfig::getBlockCode, areaCode);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoInterceptConfig> findAll = daoSupport.findAll(create);
		return findAll;
	}
}
