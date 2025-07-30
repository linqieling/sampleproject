
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.outstockcode.service.OutStockKbServcie;
import moredev.datacenter.kbcode.outstockcode.service.impl.OutStockKbServiceImpl;

/**
 * 统计出货看板数据
 * 
 * @author 林桂辉 2024-03-01
 */
public class OutStockJob implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {

		OutStockKbServcie kbOutStockServcie = new OutStockKbServiceImpl();
		// 出货看板_销售发货单信息
		kbOutStockServcie.addKbOutStockDocInfo();
		// 出货看板_当天单据的状态占比
		kbOutStockServcie.addKbOutStockDocStatus();
		// 出货看板_当天发货产品的数量TOP5
		kbOutStockServcie.addKbOutStockItemQty();
		// 出货看板_当天单据发货耗时TOP5
		kbOutStockServcie.addKbOutStockTodayTime();
		// 出货看板_最近7天库存周转率
		kbOutStockServcie.addKbOutStockInventoryRate();
	}
}
