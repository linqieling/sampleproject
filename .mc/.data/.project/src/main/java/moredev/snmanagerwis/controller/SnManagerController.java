package moredev.snmanagerwis.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.snconfigure.BussSnConfig;
import com.more.mes.base.snconfigure.func.config.ConfigOperation;
import com.more.mes.base.snconfigure.func.dto.BarcodeConfigDto;
import com.more.mes.base.snconfigure.vo.BarcodeConfigDetailVo;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import io.micrometer.core.instrument.util.StringUtils;

@RequestMapping("/webmvc/api/SnManager")
@RestController
public class SnManagerController {
	
	@PostMapping("/getSnConfigureDetail")
	public Object getSnConfigureDetail(@RequestBody String id, OpenRequestContext context) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		try {
			String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
			if (StringUtils.isBlank(dataAuth)) {
				return Result.fail("当前登录人组织机构获取不存在");
			}
			if (StringUtils.isBlank(id)) {
				return Result.fail("获取条码配置明细参数不得为空");
			}
			BarcodeConfigDto queryBean = JsonKit.fromJson(id, BarcodeConfigDto.class);
			String dataId = queryBean.getId();
			if (StringUtils.isBlank(dataId)) {
				return Result.fail("未指定条码配置信息，无法获取条码配置明细");
			}

			ConfigOperation configOperation = new ConfigOperation(daoSupport);
			List<BarcodeConfigDetailVo> configDetailList = configOperation.getConfigDetailList(dataId, dataAuth);
			Map<String, Object> map = new HashMap<String, Object>();
			if (CollectionUtils.isEmpty(configDetailList)) {
				return Result.success(map);
			}
			map.put("controlFlag", configDetailList.get(0).getIsControl());
			map.put("configDetailList", configDetailList);
			return Result.success(map);

		} catch (Exception e) {
			return Result.fail("获取条码配置明细信息失败");
		}
	}
	
	@PostMapping("/getSnConfigureDict")
	public Object getSnConfigureDict() {
		Map<Object, Object> map = new HashMap<Object, Object>();
		// 获取组织机构
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		try {
			List<Map<String, Object>> codeSegmentList = DBUtil.getDictVal("CODE_SEGMENT", "");
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				codeSegmentList = MapKeyToUpperCase.upperCaseMapList(codeSegmentList);
			}
			
			// FILL_TYPE
			List<Map<String, Object>> fillTypeList = DBUtil.getDictVal("FILL_TYPE", "");
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				fillTypeList = MapKeyToUpperCase.upperCaseMapList(fillTypeList);
			}
			
			// 获取条码生成变量进制类型数据
			List radixVariableList = BussSnConfig.getBarcodeVariables(1, dataAuth);
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				radixVariableList = MapKeyToUpperCase.upperCaseMapList(radixVariableList);
			}
			
			// 获取条码生成变量日期类型数据
			List nonRadixVariableList = BussSnConfig.getBarcodeVariables(2, dataAuth);
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				nonRadixVariableList =  MapKeyToUpperCase.upperCaseMapList(nonRadixVariableList);
			}
			
			map.put("codeSegmentList", codeSegmentList);
			map.put("radixVariableList", radixVariableList);
			map.put("nonRadixVariableList", nonRadixVariableList);
			map.put("fillTypeList", fillTypeList);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取下拉框信息失败", "default_module"));
		}

		return Result.success(map);
	}

}
