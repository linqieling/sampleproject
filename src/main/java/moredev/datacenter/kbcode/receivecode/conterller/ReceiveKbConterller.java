package moredev.datacenter.kbcode.receivecode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.more.fw.api.result.Response;

import moredev.datacenter.kbcode.receivecode.service.ReceiveKbGetInfoService;

/**
 * 获取收料看板
 * @author lgh
 *
 */
@RestController
@RequestMapping("/webmvc/api/receiveKbConterller")
public class ReceiveKbConterller {
	@Autowired
	private ReceiveKbGetInfoService receiveKbGetInfoService;
	private final Log log = LogFactory.getLog(this.getClass());
	@PostMapping("/getReceiveDocInfo")
	@ResponseBody
	public Response getReceiveKbInfo(@RequestBody Map<String, Object> map) {
		//log.info("======================================sql:2222222:==================================");
		return receiveKbGetInfoService.getReceiveKbInfo(map);
		
	}
	
	
	//	@PostMapping("/getTest")
//	@ResponseBody
//	public void getTest() throws JobExecutionException {
//		ReceiveKbJob receiveKbJob = new  ReceiveKbJob();
//		receiveKbJob.execute(null);
//		//return receiveKbGetInfoService.getReceiveKbInfo(map);
//		
//	}

	

}
