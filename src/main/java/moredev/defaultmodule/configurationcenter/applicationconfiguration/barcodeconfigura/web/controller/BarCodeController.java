package moredev.defaultmodule.configurationcenter.applicationconfiguration.barcodeconfigura.web.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.defaultmodule.configurationcenter.applicationconfiguration.barcodeconfigura.dao.BarCodeDao;

@RestController
@RequestMapping("/webmvc/api/defaultmoudule/barcode")
public class BarCodeController {
	@PostMapping("/getTableDefaultData")
	@ResponseBody
	public List<Map<String, Object>> getTableDefaultData() {
		List<Map<String, Object>> list = BarCodeDao.getTableDefaultData();
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}
	
	
	@PostMapping("/getTableDefaultDataDatabase")
	@ResponseBody
	public List<Map<String, Object>> getTableDefaultDataDatabase() {
		List<Map<String, Object>> list = BarCodeDao.getTableDefaultDataDatabase();
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}
	
}
