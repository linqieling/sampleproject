
package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.sched.task.jobx;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.dao.InventoryLoopDao;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryTactics;

/**
 * @Title 循环盘点生成盘点单
 * @Description 循环盘点生成盘点单
 * @ClassName InventoryLoopJobx
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-31 wzy 创建类
 */
public class InventoryLoopJobx implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// TODO

		InventoryLoopDao loopDao = new InventoryLoopDao();
		double capacity = 0;// 盘点单容量
		GetSnService getSnService = new GetSnService();
		// 获取当前未生成盘点的循环盘点方案
		List<WmsInventoryTactics> tacList = loopDao.getInventoryTacticsTrig();
		String docNo;
		String itemId;
		// 根据循环盘点方案生成盘点单
		if (CollKit.isNotEmpty(tacList)) {
			for (WmsInventoryTactics invTactics : tacList) {
				// 校验周期性
				BigDecimal way = invTactics.getInvSycle().subtract(invTactics.getCycleTimes());
				if (way.compareTo(new BigDecimal(0)) == 0) {
					continue;
				}
				// 获取所有仓库
				List<Map<String, Object>> whCodeList = InventoryLoopDao.getWhCodeTrig(invTactics, "1");

				// 获取库存物料种类
				List<Map<String, Object>> typeList = loopDao.getWhCodeTrig(invTactics, "");
				if (StrKit.isNotBlank(typeList.get(0).get("TYPE"))) {
					String type = typeList.get(0).get("TYPE").toString();
					// 需要盘点的总类
					if (!type.equals("0")) {
						capacity = Math.ceil(Double.valueOf(type) / Double.valueOf(way.toString()));
					}

				}
				// 判断物料种类是否大于0。
				if (capacity != 0) {
					if (invTactics.getIsDtfWh().equals("Y")) {
						for (int z = 0; z < whCodeList.size(); z++) {
							List<WmsStockInfo> stockList = loopDao.getWmsStockTrig(invTactics, capacity,
									way.compareTo(new BigDecimal(1)) == 0 ? "1" : "2",
									whCodeList.get(z).get("WH_ID").toString());
							if (CollKit.isNotEmpty(stockList)) {
								docNo = getSnService.getSnForDocNum("DJ17", "", invTactics.getCreateUser(),
										invTactics.getDataAuth());
								String docId = IdKit.simpleUUID();
								loopDao.addInventoryDoc(docId, invTactics.getCreateUser(), invTactics.getDataAuth(),
										docNo, invTactics.getTacticsUuid(), invTactics.getId(), invTactics.getInvWay(),
										invTactics.getInvRange(), invTactics.getInvMode(), "DJ17", "2", "N", "N", "1");
								for (WmsStockInfo stockInfo : stockList) {
									itemId = IdKit.simpleUUID();
									loopDao.addInventoryItem(itemId, invTactics.getCreateUser(),
											invTactics.getDataAuth(), docId, "", stockInfo.getItemCodeId(),
											stockInfo.getItemQty(), stockInfo.getWhId());
									loopDao.addInventoryDetail(docId, itemId, stockInfo.getWhId(), invTactics);
									loopDao.editWmsStockInfo(docId, itemId, invTactics, stockInfo.getWhId());
								}

							}
						}
					} else {
						List<WmsStockInfo> stockList = loopDao.getWmsStockTrig(invTactics, capacity,
								way.compareTo(new BigDecimal(1)) == 0 ? "1" : "2", null);
						if (CollKit.isNotEmpty(stockList)) {
							docNo = getSnService.getSnForDocNum("DJ17", "", invTactics.getCreateUser(),
									invTactics.getDataAuth());
							String docId = IdKit.simpleUUID();
							loopDao.addInventoryDoc(docId, invTactics.getCreateUser(), invTactics.getDataAuth(), docNo,
									invTactics.getTacticsUuid(), invTactics.getId(), invTactics.getInvWay(),
									invTactics.getInvRange(), invTactics.getInvMode(), "DJ17", "2", "N", "N", "1");
							for (WmsStockInfo stockInfo : stockList) {
								itemId = IdKit.simpleUUID();
								loopDao.addInventoryItem(itemId, invTactics.getCreateUser(), invTactics.getDataAuth(),
										docId, "", stockInfo.getItemCodeId(), stockInfo.getItemQty(),
										stockInfo.getWhId());
								loopDao.addInventoryDetail(docId, itemId, stockInfo.getWhId(), invTactics);
								loopDao.editWmsStockInfo(docId, itemId, invTactics, stockInfo.getWhId());
							}
						}
					}
				}
				invTactics.setCycleTimes(
						invTactics.getInvSycle().subtract(invTactics.getCycleTimes()).compareTo(new BigDecimal(1)) <= 0
								? new BigDecimal(0)
								: invTactics.getCycleTimes().add(new BigDecimal(1)));
				invTactics.setLastTrrigerTime(DateKit.currentTime());
				ServiceFacade.getDaoSupport().update(invTactics);
			}

		}

	}

}
