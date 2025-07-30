package moredev.configinfo.templateconfig.onlineprintconfig.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.common.cls.command.MultilingualUtil;
import moredev.configinfo.templateconfig.onlineprintconfig.dao.OnlinePrintConfigDaoImpl;
import moredev.configinfo.templateconfig.onlineprintconfig.model.entity.OnlinePrintConfig;

@Service
public class OnlinePrintConfigServiceImpl  extends BaseServiceImpl implements IOnlinePrintConfigService{
	
	OnlinePrintConfigDaoImpl onlinePrintConfigDaoImpl = new OnlinePrintConfigDaoImpl();
	
	@Override
	public void compareParam(InsertForm InsertForm,UserPrincipal userPrincipal) {
		OnlinePrintConfig onlinePrintConfig = new OnlinePrintConfig();
		onlinePrintConfig.setDataAuth(userPrincipal.getDataAuth());
		List<String> custCodeId = InsertForm.getItemValue("custCodeId", List.class, null);
		onlinePrintConfig.setCustCodeId(StrKit.isNotBlank(custCodeId)&&custCodeId.size()>0?custCodeId.get(0):null);
		List<String> modelBomId = InsertForm.getItemValue("modelBomId",List.class, null);
		onlinePrintConfig.setModelBomId(StrKit.isNotBlank(modelBomId)&&modelBomId.size()>0?modelBomId.get(0):null);
		onlinePrintConfig.setProductStep(InsertForm.getItemValueAsString("productStep", null));
		onlinePrintConfig.setGroupId(InsertForm.getItemValueAsString("groupId", null));
		onlinePrintConfig.setItemModel(InsertForm.getItemValueAsString("itemModel", null));
		onlinePrintConfig.setIsValid(InsertForm.getItemValueAsString("isValid", null));
		List<Map<String,Object>> dataList = onlinePrintConfigDaoImpl.getOnlinePrintConfigCount(onlinePrintConfig);
		if(StrKit.isNotBlank(dataList) && dataList.size()>0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该配置已存在，不允许再次新增", "default_module"));
		}
	}
	
	@Override
	public void compareParam(UpdateForm updateForm,UserPrincipal userPrincipal) {
		OnlinePrintConfig onlinePrintConfig = new OnlinePrintConfig();
		onlinePrintConfig.setDataAuth(userPrincipal.getDataAuth());
		List<String> custCodeId = updateForm.getItemValue("custCodeId", List.class, null);
		onlinePrintConfig.setCustCodeId(StrKit.isNotBlank(custCodeId)&&custCodeId.size()>0?custCodeId.get(0):null);
		List<String> modelBomId = updateForm.getItemValue("modelBomId",List.class, null);
		onlinePrintConfig.setModelBomId(StrKit.isNotBlank(modelBomId)&&modelBomId.size()>0?modelBomId.get(0):null);
		onlinePrintConfig.setProductStep(updateForm.getItemValueAsString("productStep", null));
		onlinePrintConfig.setGroupId(updateForm.getItemValueAsString("groupId", null));
		onlinePrintConfig.setItemModel(updateForm.getItemValueAsString("itemModel", null));
		onlinePrintConfig.setId(updateForm.getItemValueAsString("id", null));
		List<Map<String,Object>> dataList = onlinePrintConfigDaoImpl.getOnlinePrintConfigCount(onlinePrintConfig);
		if(StrKit.isNotBlank(dataList) && dataList.size()>0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该配置已存在有效数据！", "default_module"));
		}
	}

	@Override
	public Response getPringUrl(Map<String, Object> map) {
		// TODO Auto-generated method stub
		String templateId = StrKit.toString(map.get("templateId"));
		List<String> list=new ArrayList<String> ();
		LabelTemplate  labelTemplate=onlinePrintConfigDaoImpl.getCoLabelTemplatePrintById(templateId);
		
		if (StrKit.isNotBlank(labelTemplate.getSampleMap())) {
			String smapleUrl=labelTemplate.getSampleMap();
			String openFileUrl = ServiceFacade.getStorageService().getOpenFileUrl(smapleUrl);
			list.add(openFileUrl);
		}else {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("没有可预览的图片"));
		}
		return Result.success(list);
	}

}
