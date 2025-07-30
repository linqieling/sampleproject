
package moredev.agv.dispatch.trigger;

import cn.hutool.core.convert.Convert;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.DisableSysTransaction;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.init.web.service.GetContainerB;
import moredev.agv.init.web.service.InitAreaService;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 * @Title B类物料调度任务
 * @description B类物料调度任务
 * @ClassName DispatchMaterialB.java
 * @author mkc
 * @version 1.0 developer 2023年6月26日 下午3:25:38 created
 * @see DispatchMaterialB.java
 * @since 2023年6月26日 下午3:25:38
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class DispatchMaterialB implements Job {
	private final Logger log = LoggerFactory.getLogger(This.class);

	@SuppressWarnings("unchecked")
	@DisableSysTransaction
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		InitAreaService initAreaService = new InitAreaService();
		Map<String, Object> paramMap = new HashMap<>();
		Map<String, Object> resMap = new HashMap<>();
		String errorMsg = "";
		/*
			B类自动调度分容器和物料两种情况
			1.容器：
			    1）根据空闲的库位找到工作中心
			    2）再根据工作中心找排程工单物料
			    3）根据物料绑定的工艺，判断工作中心对应工序是不是首工序(容器不同)
			    4）根据配置的首工序容器/容器的优先级、配送库位、拣货策略匹配库存中的SN
			
			2.物料：
			    1）根据第一条排序工单获取配送BOM物料(可能多条)
			    2）根据BOM物料找关键物料配置的工序(可能多条)
			    3）再根据工序找到工作中心
			    4）再根据工作中心找配送库位(可能多条)
			    5）根据绑定的容器配置的优先级过滤物料在库存中SN
		 */
		//获取空闲的主库位、主库位被占用但是备库位空闲   的主库位(排除掉AB类人工指定批次的出入库的库位)
		String sql = "SELECT DISTINCT TWA.DATA_AUTH,TWA.ID,TWA.AREA_NAME,TWA.AREA_SN,TALS.AREA_TYPE,\n" +
				"TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,TALS.ITEM_CODE_ID,TALS.WORKSTATION_ID,TALS.IS_CONTAINER,TAA.FLOOR,\n" +
				"TAC.DELIVERY_WH_ID,TAC.IN_WH_ID,TAC.SECOND_IN_WH,TWA.ID AS AREA_ID_SEL,'1' AS IS_DISPATCH\n" +
				"FROM T_WMS_AREA TWA\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN T_WMS_AREA TWAR ON TALS.RESERVE_STORAGE_ID = TWAR.ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
				"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TALS.ITEM_CODE_ID\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS2 ON TASS2.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
				"LEFT JOIN (\n" +
				"    SELECT SUM(TWSI.ITEM_QTY) AS ITEM_QTY,TWSI.STORAGE_ID FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" +
				") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" +
				"WHERE TALS.AREA_TYPE = 'B'\n" +
				"AND TALS.IS_CONTAINER = '1'\n" +
				"AND (TWSI.ITEM_QTY IS NULL OR TWSI.ITEM_QTY = 0)\n" +
				"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0' OR TASS2.STATUS IS NULL OR TASS2.STATUS = '0')\n" +
				"AND NOT EXISTS(\n" +
				"    SELECT 1 FROM T_AGV_LINE_STORAGE TALS2 WHERE TALS2.RESERVE_STORAGE_ID = TWA.ID\n" +
				")\n" +
				"AND NOT EXISTS(\n" +
				"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
				")\n";
		List<Map<String, Object>> freeAreaList = daoSupport.queryForMapList(sql);
		if (freeAreaList != null && !freeAreaList.isEmpty()) {
			freeAreaList = MapKeyToUpperCase.upperCaseMapList(freeAreaList);
			//容器直接调用AB类库位初始化的方法
			paramMap.put("tableList", freeAreaList);
			paramMap.put("type", "1");
			resMap = initAreaService.init(paramMap);
			if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
				errorMsg = "B类容器库位调度任务失败：" + Convert.toStr(resMap.get("msg"));
			}
		}else{
			errorMsg = "B类容器库位调度任务失败：无空闲的容器库位！";
		}

		//物料初始化直接调用自动调度的方法
		Map<String, Object> tableMap = new HashMap<>();
		tableMap.put("IS_CONTAINER", "0");
		tableMap.put("IS_DISPATCH", "1");
		GetContainerB cb = new GetContainerB();
		resMap = cb.getContainerB(tableMap);
		errorMsg += "B类物料调度接口返回:" + Convert.toStr(resMap.get("msg"));
		List<Map<String, Object>> snListNew = (List<Map<String, Object>>) resMap.get("result");
		//记录日志
		//TODO 自动调度不知道组织机构，先用默认机构数据
		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
		String deptId = "5f374e50f4b14de2b43227335901bbf2";
		String userId = "1";
		resMap = initAreaService.saveLog(snListNew, "0", "1", dataAuth, deptId, userId, 0);
		if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code"), ""))) {
			errorMsg += "B类物料调度任务日志记录失败" + Convert.toStr(resMap.get("msg"));
		}
		log.error(errorMsg);
		throw new JobExecutionException(errorMsg);
	}
}
