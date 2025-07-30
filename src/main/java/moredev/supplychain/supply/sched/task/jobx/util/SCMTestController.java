package moredev.supplychain.supply.sched.task.jobx.util;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.timer.JobExecutionException;

import moredev.supplychain.supply.sched.task.jobx.SyncPoReceiveSN;

@RestController
@RequestMapping("/webmvc/api/warehouseprinting/localprint")
public class SCMTestController {

	@PostMapping("/test")
	@ResponseBody
	public void getItemSnList() throws JobExecutionException {
		SyncPoReceiveSN jobx = new SyncPoReceiveSN();
		jobx.execute(null);
	}
}
