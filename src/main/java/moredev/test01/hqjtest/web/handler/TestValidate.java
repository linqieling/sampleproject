package moredev.test01.hqjtest.web.handler;

import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
//import com.more.fw.api.exception.ExtApiException;
//import com.more.fw.api.result.ResponseCode;
//import com.more.fw.sdk.ServiceFacade;

public class TestValidate extends CommonInsertHandlerValidateAdapter{

	@Override
	void execute(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) {
		// TODO Auto-generated method stub
//		throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("原单返工禁止修改工艺", "default_module"));
	}

}
