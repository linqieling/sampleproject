package moredev.wmsinfo.receivemanagement.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;

import moredev.wmsinfo.receivemanagement.service.WmsRecevicePrintInfoService;

/**
 * 描述：打印SN信息表接口
 * @author yjh
 * 2023-11-21
 */
@RestController
@RequestMapping("/webmvc/api/wms/wmsRecevicePrintInfo")
public class WmsRecevicePrintInfoController {
	
	@Autowired
	WmsRecevicePrintInfoService recevicePrintInfoService;
	
	/**
	 * 获取物料拓展表的信息以及最小包装数
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@PostMapping("/getMinPackQty")
	@ResponseBody
	public Object getMinPackQty(@RequestBody Map<String, Object> resMap) {
		return recevicePrintInfoService.getMinPackQty(resMap);
	}
	
	/**
	 * 获取超收发信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@PostMapping("/getExcessInfo")
	@ResponseBody
	public Object getExcessInfo(@RequestBody Map<String, Object> resMap) {
		return recevicePrintInfoService.getExcessInfo(resMap);
	}
	
	/**
	 *  添加打印信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@PostMapping("/addWmsRecevicePrintInfo")
	@ResponseBody
	@RepeatSubmit
	public Object addWmsRecevicePrintInfo(@RequestBody Map<String, Object> resMap) {
		return recevicePrintInfoService.addWmsRecevicePrintInfo(resMap);
	}
	
	/**
	 *  根据打印单据的单据类型获取是否超收发信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@PostMapping("/getExcessInfoByDocType")
	@ResponseBody
	public Object getExcessInfoByDocType(@RequestBody Map<String, Object> resMap) {
		return recevicePrintInfoService.getExcessInfoByDocType(resMap);
	}
	
	/**
	 *  根据传入的物料SN集合更新打印时间
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@PostMapping("/updatePrintTimeBySnList")
	@ResponseBody
	public Object updatePrintTimeBySnList(@RequestBody Map<String, Object> resMap) {
		return recevicePrintInfoService.updatePrintTimeBySnList(resMap);
	}
}
