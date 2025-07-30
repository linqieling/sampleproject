package moredev.wmsinfo.stockmanage.sched.task.jobx;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.timer.JobExecutionException;


@RestController
@RequestMapping("/webmvc/api/demo")
public class Test01 {
	
	@PostMapping("/test01")
	public String test01() throws JobExecutionException {
		RecheckStrockTrig recheckStrockTrig=new RecheckStrockTrig();
		recheckStrockTrig.execute(null);
		return "1";
	}

}
