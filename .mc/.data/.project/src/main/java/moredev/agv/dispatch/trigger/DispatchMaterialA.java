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

import moredev.agv.init.web.service.InitAreaService;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 * @Title A类物料调度任务
 * @description A类物料调度任务
 * @ClassName DispatchMaterialA.java
 * @author mkc
 * @version 1.0 developer 2023年6月26日 上午10:17:29 created
 * @see DispatchMaterialA.java
 * @since 2023年6月26日 上午10:17:29
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class DispatchMaterialA implements Job {
	private final Logger log = LoggerFactory.getLogger(This.class);

	@DisableSysTransaction
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		InitAreaService initAreaService = new InitAreaService();
		//排除掉AB类人工指定批次的出入库的库位
		List<Map<String,Object>> freeAreaList = daoSupport.queryForMapList("SELECT DISTINCT TWA.DATA_AUTH,TWA.ID,TWA.AREA_NAME,TALS.AREA_TYPE,\n" +
				"TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,TALS.ITEM_CODE_ID,TALS.WORKSTATION_ID,TALS.IS_CONTAINER,TAA.FLOOR,\n" +
				"TAC.DELIVERY_WH_ID,TAC.IN_WH_ID,TAC.SECOND_IN_WH,TWA.ID AS AREA_ID_SEL,'1' AS IS_DISPATCH\n" +
				"FROM T_WMS_AREA TWA\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN T_WMS_AREA TWAR ON TALS.RESERVE_STORAGE_ID = TWAR.ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
				"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TALS.ITEM_CODE_ID\n" +
				"LEFT JOIN (\n" +
				"    SELECT SUM(TWSI.ITEM_QTY) AS ITEM_QTY,TWSI.STORAGE_ID FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" +
				") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.STORAGE_ID\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS2 ON TASS2.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
				"WHERE TALS.AREA_TYPE = 'A'\n" +
				"AND (TWSI.ITEM_QTY IS NULL OR TWSI.ITEM_QTY = 0)\n" +
				"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0' OR TASS2.STATUS IS NULL OR TASS2.STATUS = '0')\n" +
				"AND NOT EXISTS(\n" +
				"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
				")");
		if(freeAreaList == null || freeAreaList.isEmpty()){
			log.error("没有空闲的A类仓库！");
			throw new JobExecutionException("没有空闲的A类仓库！");
		}
		freeAreaList = MapKeyToUpperCase.upperCaseMapList(freeAreaList);
		//直接调用AB类库位初始化的方法
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("tableList", freeAreaList);
		Map<String, Object> resMap = initAreaService.init(paramMap);
		if(ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))){
			log.error("A类物料调度任务失败：\r\n{}", resMap.get("msg"));
			throw new JobExecutionException("A类物料调度任务失败：" + resMap.get("msg"));
		}
	}
}