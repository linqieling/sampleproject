package moredev.datacenter.kbcode.common;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.sched.task.jobx.InventoryJob;
import moredev.datacenter.kbcode.sched.task.jobx.IqcKbJob;
import moredev.datacenter.kbcode.sched.task.jobx.LineKbJob;
import moredev.datacenter.kbcode.sched.task.jobx.OutStockJob;
import moredev.datacenter.kbcode.sched.task.jobx.ProduceKbJob;
import moredev.datacenter.kbcode.sched.task.jobx.ReceiveKbJob;
import moredev.datacenter.kbcode.sched.task.jobx.WorkShopJob;

@RestController
@RequestMapping("/webmvc/api/jobConterller")
public class TestConterller {
	
	@PostMapping("/getReceiveJob")
	@ResponseBody
	public void getReceiveDocInfoJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		ReceiveKbJob receiveKbJob=new ReceiveKbJob();
		receiveKbJob.execute(null);
		
	}
	
	
	@PostMapping("/getOutStockJob")
	@ResponseBody
	public void getOutStockJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		OutStockJob outStockJob=new OutStockJob();
		outStockJob.execute(null);
	}
	
	@PostMapping("/getInventoryJob")
	@ResponseBody
	public void getInventoryJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		InventoryJob inventoryJob=new InventoryJob();
		inventoryJob.execute(null);
	}
	
	@PostMapping("/getIqcKbJob")
	@ResponseBody
	public void getIqcKbJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		IqcKbJob inventoryJob=new IqcKbJob();
		inventoryJob.execute(null);
	}
	
	@PostMapping("/getLineKbJob")
	@ResponseBody
	public void getLineKbJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		LineKbJob lineKbjob=new LineKbJob();
		lineKbjob.execute(null);
	}
	
	
	@PostMapping("/getProduceKbJob")
	@ResponseBody
	public void getProduceKbJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		ProduceKbJob produceKbJob=new ProduceKbJob();
		produceKbJob.execute(null);
	}
	
	
	@PostMapping("/getWorkShopJob")
	@ResponseBody
	public void getWorkShopJob(@RequestBody Map<String, Object> map) throws JobExecutionException {
		WorkShopJob workShopJob=new WorkShopJob();
		workShopJob.execute(null);
	}
}
