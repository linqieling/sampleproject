package com.more.mes.base.syslog;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:系统日志获取接口
 * @version 1.0
 * @author hqj
 * @date 2022年8月26日 下午5:31:40
 */
@RestController
@RequestMapping("/webmvc/api/syslog")
public class SysLogController {
	@GetMapping("/get/{data_id}")
	@ResponseBody
	public List<Map<String, Object>> getSysLog(@PathVariable("data_id") String data_id) {
		BussSysOperationLog bsol = new BussSysOperationLog();
		List<Map<String, Object>> sysOperationLog = bsol.getSysOperationLog(data_id);
		return sysOperationLog;
	}
	
	@GetMapping("/getDetail/{log_id}")
	@ResponseBody
	public List<Map<String, Object>> getDtailSysLog(@PathVariable("log_id") String log_id) {
		BussSysOperationLog bsol = new BussSysOperationLog();
		List<Map<String, Object>> sysOperationDetailLog = bsol.getSysOperationDetailLog(log_id);
		return sysOperationDetailLog;
	}
}
