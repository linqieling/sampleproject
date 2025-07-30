package moredev.test01.hqjtest.web.handler;

import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;

abstract class CommonInsertHandlerValidateAdapter {
	
	abstract void execute(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList);
}
