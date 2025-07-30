package com.more.mes.base.wms.stockmateria.func;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.buss.db.wmsinfo.WmsFreezeInfo;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.stockmateria.BussStockMateria;
import com.more.mes.base.wms.stockmateria.bean.Frozen;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

/**
 * @ClassName FrozenAddController
 * @Description: 冻结解冻界面操作
 * @version v1.0
 * @author lgh
 * @date 2022年10月20日上午9:57:58
 */
@RestController
@RequestMapping("/webmvc/api/Frozenm")
public class FrozenAddController {

	/**
	 * @Description: 冻结解冻功能
	 * @param frozen 冻结解冻对象
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月20日 上午9:32:16
	 */
	@PostMapping("/getStrockSn")
	@ResponseBody
	public int getStrockSn(@RequestBody Frozen frozen) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		int flag = 1;
		try {
			transactionStatus = transactionManager.getTransaction();
			// Y 冻结 N 解冻
			String isfreeze = "Y";
			// 从前端获取是否冻结还是解冻
			String frozemflag = frozen.getFrozenmflag();
			if (frozemflag.equals("1")) {
				isfreeze = "Y";
			} else {
				isfreeze = "N";
			}
			String foSns = frozen.getItemSns();
			String[] strSns = foSns.split(",");
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			// 获取系统时间
			Date now = new Date();
			List<WmsStockInfo> stockList = new ArrayList<WmsStockInfo>();
			List<WmsStockInfo> stockListFreeze = new ArrayList<WmsStockInfo>();
			List<WmsFreezeInfo> freezeList = new ArrayList<WmsFreezeInfo>();
			WmsStockInfo wmsStockInfo = new WmsStockInfo();
			WmsFreezeInfo wmsFreezeInfo = new WmsFreezeInfo();
			String sql = "";
			// 获取库存物料信息
			sql = "SELECT T.ID,T.DEPT_ID,T.CREATE_USER,T.DATA_AUTH,"
					+ "T.IS_FREEZE,T.ITEM_QTY,T.ITEM_LOT,T.WH_ID,T.ITEM_SN,T.SUPPLIER_ID,T.CUST_ID,"
					+ "T.QC_STATUS,T.QC_STATUS,T.ITEM_CODE_ID FROM T_WMS_STOCK_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH = ?";
			// 获取仓库冻结信息
			String sql2 = "SELECT ID,DEPT_ID,DATA_AUTH,CUST_ID,ERROR_FLAG,"
					+ "FREEZE_EMP,FREEZE_FLAG,FREEZE_MEMO,FREEZE_TIME,"
					+ "ITEM_NUM,ITEM_SN,LOT,SUPPLIER_ID, THAW_EMP,THAW_MEMO,THAW_TIME,WH_ID,"
					+ "CONNECT_DOC,INSPECT_SN,PRODUCE_DATE,RECEIVE_DATE,ITEM_CODE_ID"
					+ " FROM T_WMS_FREEZE_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
			for (int i = 0; i < strSns.length; i++) {
				// 数据库查询库存信息
				wmsStockInfo = ServiceFacade.getDaoSupport().queryForBean(sql,
						new Object[] { strSns[i], userPrincipal.getDataAuth() }, WmsStockInfo.class);
				// 数据库查询仓库冻结信息
				wmsFreezeInfo = ServiceFacade.getDaoSupport().queryForBean(sql2,
						new Object[] { strSns[i], userPrincipal.getDataAuth() }, WmsFreezeInfo.class);
				if (wmsFreezeInfo != null) {
					// 冻结信息表已存在该SN
					stockListFreeze.add(wmsStockInfo);
					freezeList.add(wmsFreezeInfo);
				} else {
					stockList.add(wmsStockInfo);
				}

			}
			// 1冻结
			if (frozemflag.equals("1")) {
				BussStockMateria bussStockMateria = new BussStockMateria();
				// 报废之前先移除盘点单中待盘点和盘点中的物料SN
				for (int i = 0; i < strSns.length; i++) {
					Object res = bussStockMateria.removeInventoryItemSn(userPrincipal.getDataAuth(), strSns[i],
							userPrincipal.getUserDetails().getLoginName());
				}

				if (!stockList.isEmpty()) {
					for (int i = 0; i < stockList.size(); i++) {
						WmsStockInfo wmsStockInfo1 = stockList.get(i);
						WmsFreezeInfo wmsFreeze = new WmsFreezeInfo();
						// 冻结时间
						wmsFreeze.setFreezeTime(now);
						// 创建时间
						wmsFreeze.setCreateTime(now);
						// 关联单号
						wmsFreeze.setConnectDoc(frozen.getConnectDoc());
						// 检验单号
						wmsFreeze.setInspectSn(frozen.getInspectSn());
						// 冻结时间
						wmsFreeze.setFreezeMemo(frozen.getFreezeMemo());
						wmsFreeze.setItemCodeId(wmsStockInfo1.getItemCodeId());
						// id
						wmsFreeze.setId(IdKit.fastSimpleUUID());
						// 物料SN
						wmsFreeze.setItemSn(wmsStockInfo1.getItemSn());
						// 仓库编号
						wmsFreeze.setWhId(wmsStockInfo1.getWhId());
						// 物料号
						wmsFreeze.setItemCode(wmsStockInfo1.getItemCode());
						// 物料数量
						wmsFreeze.setItemNum(wmsStockInfo1.getItemQty());
						// 批次号
						wmsFreeze.setLot(wmsStockInfo1.getItemLot());
						// 客户Id
						wmsFreeze.setCustId(wmsStockInfo1.getCustId());
						// 供应商编号
						wmsFreeze.setSupplierId(wmsStockInfo1.getSupplierId());
						// 冻结状态 1 冻结 2 解冻
						wmsFreeze.setFreezeFlag(isfreeze);
						// 冻结前产品状态
						wmsFreeze.setErrorFlag(wmsStockInfo1.getQcStatus());
						// 操作人
						wmsFreeze.setDataAuth(userPrincipal.getDataAuth());
						// 冻结操作人
						wmsFreeze.setFreezeEmp(userPrincipal.getUserDetails().getName());
						wmsFreeze.setDeptId(userPrincipal.getDeptId());
						// 创建人
						wmsFreeze.setCreateUser(userPrincipal.getUserId());
						// 创建时间
						wmsFreeze.setCreateTime(now);
						ServiceFacade.getDaoSupport().insert(wmsFreeze);
						wmsStockInfo1.setIsFreeze(isfreeze);
						ServiceFacade.getDaoSupport().update(wmsStockInfo1);

					}
				}
				if (!freezeList.isEmpty()) {
					for (int i = 0; i < freezeList.size(); i++) {
						WmsFreezeInfo wmsFreezeInfo1 = freezeList.get(i);
						WmsStockInfo wmsStockInfo1 = stockListFreeze.get(i);
						wmsFreezeInfo1.setFreezeFlag(isfreeze);
						wmsFreezeInfo1.setThawMemo(frozen.getThawMemo());
						wmsFreezeInfo1.setFreezeEmp(userPrincipal.getUserDetails().getName());
						wmsFreezeInfo1.setFreezeTime(now);
						wmsFreezeInfo1.setFreezeMemo(frozen.getFreezeMemo());
						wmsStockInfo1.setIsFreeze(isfreeze);
						// 修改人
						wmsFreezeInfo1.setEditUser(userPrincipal.getUserId());
						// 修改时间
						wmsFreezeInfo1.setEditTime(now);
						// 修改人
						wmsStockInfo1.setEditUser(userPrincipal.getUserId());
						// 修改时间
						wmsStockInfo1.setEditTime(now);
						ServiceFacade.getDaoSupport().update(wmsFreezeInfo1, false);
						ServiceFacade.getDaoSupport().update(wmsStockInfo1);
					}
				}
				flag = 1;
			} else {
				// 解冻
				if (!freezeList.isEmpty()) {
					for (int i = 0; i < freezeList.size(); i++) {
						WmsFreezeInfo wmsFreezeInfo1 = freezeList.get(i);
						WmsStockInfo wmsStockInfo1 = stockListFreeze.get(i);
						wmsFreezeInfo1.setThawTime(now);
						wmsFreezeInfo1.setFreezeFlag(isfreeze);
						// 解冻原因
						wmsFreezeInfo1.setThawMemo(frozen.getThawMemo());
						// 解冻操作员
						wmsFreezeInfo1.setThawEmp(userPrincipal.getUserDetails().getName());
						wmsStockInfo1.setIsFreeze(isfreeze);
						// 修改人
						wmsFreezeInfo1.setEditUser(userPrincipal.getUserId());
						// 修改时间
						wmsFreezeInfo1.setEditTime(now);
						// 修改人
						wmsStockInfo1.setEditUser(userPrincipal.getUserId());
						// 修改时间
						wmsStockInfo1.setEditTime(now);
						ServiceFacade.getDaoSupport().update(wmsFreezeInfo1, false);
						ServiceFacade.getDaoSupport().update(wmsStockInfo1);
					}
				} 
				if (!stockList.isEmpty()) {
					for (int i = 0; i < stockList.size(); i++) {
						WmsStockInfo wmsStockInfo1 = stockList.get(i);
						WmsFreezeInfo wmsFreeze = new WmsFreezeInfo();
						// 解冻时间
						wmsFreeze.setThawTime(now);
						// 创建时间
						wmsFreeze.setCreateTime(now);
						// 关联单号
						wmsFreeze.setConnectDoc(frozen.getConnectDoc());
						// 检验单号
						wmsFreeze.setInspectSn(frozen.getInspectSn());
						// 解冻时间
						wmsFreeze.setThawMemo(frozen.getFreezeMemo());
						// id
						wmsFreeze.setId(IdKit.fastSimpleUUID());
						// 物料SN
						wmsFreeze.setItemSn(wmsStockInfo1.getItemSn());
						// 仓库编号
						wmsFreeze.setWhId(wmsStockInfo1.getWhId());
						// 物料号
						wmsFreeze.setItemCode(wmsStockInfo1.getItemCode());
						// 物料数量
						wmsFreeze.setItemNum(wmsStockInfo1.getItemQty());
						// 批次号
						wmsFreeze.setLot(wmsStockInfo1.getItemLot());
						// 客户Id
						wmsFreeze.setCustId(wmsStockInfo1.getCustId());
						// 供应商编号
						wmsFreeze.setSupplierId(wmsStockInfo1.getSupplierId());
						// 冻结状态 1 冻结 2 解冻
						wmsFreeze.setFreezeFlag(isfreeze);
						// 冻结前产品状态
						wmsFreeze.setErrorFlag(wmsStockInfo1.getQcStatus());
						// 操作人
						wmsFreeze.setDataAuth(userPrincipal.getDataAuth());
						// 解冻操作人
						wmsFreeze.setThawEmp(userPrincipal.getUserDetails().getName());
						wmsFreeze.setDeptId(userPrincipal.getDeptId());
						// 创建人
						wmsFreeze.setCreateUser(userPrincipal.getUserId());
						// 创建时间
						wmsFreeze.setCreateTime(now);
						ServiceFacade.getDaoSupport().insert(wmsFreeze);
						wmsStockInfo.setIsFreeze(isfreeze);
						// 修改人
						wmsStockInfo.setEditUser(userPrincipal.getUserId());
						wmsStockInfo.setEditTime(now);
						ServiceFacade.getDaoSupport().update(wmsStockInfo);
					}
				}
				flag = 2;
			}
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),e.getMessage());
		}
		return flag;
	}

	/**
	 * @Description: 根据输入SN查询物料信息
	 * @param itemSn   物料SN
	 * @param isFreeze 是否冻结
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月20日 上午9:54:00
	 */
	@PostMapping("/GetFreezeItemBySn")
	@ResponseBody
	public List<Map<String, Object>> GetFreezeItemBySn() {	
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String itemSn=data.optString("itemSn");
		String isFreeze=data.optString("isFreeze");
		String sql = "SELECT DISTINCT T.ITEM_SN  ITEM_SN,\r\n" + "                T.ID,\r\n"
				+ "                T1.ITEM_CODE  ITEM_CODE,\r\n" + "                T.ITEM_LOT   ITEM_LOT,\r\n"
				+ "                T1.ITEM_NAME ITEM_NAME,\r\n" + "                T1.ITEM_SPEC ITEM_SPEC,\r\n"
				+ "                T2.CUSTOMER  CUST_NAME,\r\n" + "                T3.SUPPLIER_NAME SUP_NAME,\r\n"
				+ "                T.ITEM_QTY    ITEM_NUM,\r\n" + "                T4.AREA_NAME  WH_NAME,\r\n"
				+ "                T.IS_FREEZE\r\n" + "  FROM T_WMS_STOCK_INFO T\r\n" + "  LEFT JOIN T_CO_ITEM T1\r\n"
				+ "    ON T.item_code_id = T1.ID\r\n" + "  LEFT JOIN T_CO_CUSTOMER T2\r\n"
				+ "    ON T.CUST_ID = T2.ID\r\n" + "  LEFT JOIN T_CO_SUPPLIER T3\r\n"
				+ "    ON T.supplier_id = T3.id\r\n" + "  LEFT JOIN T_WMS_AREA T4\r\n" + "    ON T.WH_ID = T4.ID\r\n"
				+ " where T.ITEM_SN = ?\r\n" + "   AND T.IS_FREEZE = ?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, itemSn, isFreeze);
		if (CollKit.isNotEmpty(list)) {
			ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		}
		
		return list;

	}

	public static void main(String[] args) {
		String sql = "SELECT DISTINCT T.ITEM_SN  ITEM_SN,\r\n" + "                T.ID,\r\n"
				+ "                T1.ITEM_CODE  ITEM_CODE,\r\n" + "                T.ITEM_LOT   ITEM_LOT,\r\n"
				+ "                T1.ITEM_NAME ITEM_NAME,\r\n" + "                T1.ITEM_SPEC ITEM_SPEC,\r\n"
				+ "                T2.CUSTOMER  CUST_NAME,\r\n" + "                T3.SUPPLIER_NAME SUP_NAME,\r\n"
				+ "                T.ITEM_QTY    ITEM_NUM,\r\n" + "                T4.AREA_NAME  WH_NAME,\r\n"
				+ "                T.IS_FREEZE\r\n" + "  FROM T_WMS_STOCK_INFO T\r\n" + "  LEFT JOIN T_CO_ITEM T1\r\n"
				+ "    ON T.item_code_id = T1.ID\r\n" + "  LEFT JOIN T_CO_CUSTOMER T2\r\n"
				+ "    ON T.CUST_ID = T2.ID\r\n" + "  LEFT JOIN T_CO_SUPPLIER T3\r\n"
				+ "    ON T.supplier_id = T3.id\r\n" + "  LEFT JOIN T_WMS_AREA T4\r\n" + "    ON T.WH_ID = T4.ID\r\n"
				+ " where T.ITEM_SN = ?\r\n" + "   AND T.IS_FREEZE = ?";
		System.out.println(sql);
	}

	/**
	 * 
	 * @MethodName: lightUp
	 * @Description: 亮灯
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/lightUp/{whId}", method = RequestMethod.POST)
	@ResponseBody
	public Object lightUp(@PathVariable("whId") String whId) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return light(userPrincipal.getDataAuth(), whId, "7", userPrincipal.getLoginName(), userPrincipal.getLocale());
	}

	/**
	 * 
	 * @MethodName: lightOff
	 * @Description: 灭灯
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/lightOff/{whId}", method = RequestMethod.POST)
	@ResponseBody
	public Object lightOff(@PathVariable("whId") String whId) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return light(userPrincipal.getDataAuth(), whId, "8", userPrincipal.getLoginName(), userPrincipal.getLocale());
	}

	public Object light(String dataAuth, String whCode, String type, String loginName, String mLang) {
		// TODO Auto-generated method stub
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String res = this.light(dataAuth, null, whCode, null, null, type, null, loginName, mLang);
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(ResponseCode.BAD_REQUEST, res);
			}
			WmsArea area = ServiceFacade.getDaoSupport().find(whCode, WmsArea.class);
			this.ExecuteLightUp(area.getAreaSn(), dataAuth);
			transactionManager.commit(status);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}

		return Result.success(getLightResMsg(type));
	}

	private String getLightResMsg(String type) {
		String msg = "";
		switch (type) {
		case "7":
			msg = ServiceFacade.getMessageSource().getProText("亮灯成功", "default_module");
			break;
		case "8":
			msg = ServiceFacade.getMessageSource().getProText("灭灯成功", "default_module");
			break;
		default:
			break;
		}
		return msg;
	}

	/**
	 * 
	 * 根据单据号和组织机构 获取单据亮灯的命令信息
	 * 
	 * @param docNo       单据号
	 * @param dataAuth    组织机构
	 * @param modelAction
	 */
	private void ExecuteLightUp(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		try {
			List<WmsBackupMatCmd> cmdList = getcmdList(docNo, dataAuth);
			String cmd = null;
			if (cmdList != null && cmdList.size() > 0) {
				int num = cmdList.size();
				String offCmd = "";// 灭灯
				String ligCmd = "";// 亮灯
				String flaCmd = "";// 闪灯
				for (int i = 0; i < num; i++) {
					cmd = (String) cmdList.get(i).getCmd();
					if (StrKit.isNotBlank(cmd) && !"null".equals(cmd)) {
						if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
							String[] cmdStr = cmd.split("@@OFF");
							offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@LIGHT") != -1) { // 有亮灯指令
							String[] cmdStr = cmd.split("@@LIGHT");
							ligCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@FLASH") != -1) { // 有闪灯指令
							String[] cmdStr = cmd.split("@@FLASH");
							flaCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
					}
				}
				String lightCmd = offCmd + ligCmd + flaCmd;
				com.more.led.executor.Shelfexecutor shelf = new com.more.led.executor.Shelfexecutor();
				Boolean isTrue = shelf.Execute(lightCmd);
			}
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
	}

	/**
	 * 
	 * 根据单号 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth    组织机构
	 * @param docNo       单据号
	 * @param whCode      仓库
	 * @param type        操作类型
	 * @param modelAction
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String type, String loginName, String mLang) {
		return this.light(dataAuth, docNo, whCode, null, null, type, null, loginName, mLang);
	}

	/**
	 * 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth  组织机构(M_DATA_AUTH)
	 * @param docNo     单据号(M_DOC_NO)
	 * @param whCode    仓库(M_WH_CODE)
	 * @param storageSn 库位(M_STORAGE_SN)
	 * @param sn        物料条码(M_SN)
	 * @param mark      操作码(M_MARK) 用户(M_EMP)
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCodeId, String loginName, String mLang) {
		return light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null, itemCodeId, loginName,
				mLang);
	}

	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang) {
		// TODO Auto-generated method stub
		Map<String, Object> inArgIndexValueMap = new HashMap<String, Object>();
		inArgIndexValueMap.put("M_DATA_AUTH", dataAuth);
		inArgIndexValueMap.put("M_DOC_NO", docNo);
		inArgIndexValueMap.put("M_WH_ID", whCode);
		inArgIndexValueMap.put("M_STORAGE_ID", storageSn);
		inArgIndexValueMap.put("M_SN", sn);
		inArgIndexValueMap.put("M_ITEM_CODE", itemCode);
		inArgIndexValueMap.put("M_ITEM_CODE_ID", itemCodeId);
		inArgIndexValueMap.put("M_LOT", lot);
		inArgIndexValueMap.put("M_CUSTOMER", customer);
		inArgIndexValueMap.put("M_MARK", mark);
		inArgIndexValueMap.put("M_EMP", loginName);
		inArgIndexValueMap.put("M_LANG", mLang);
		Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_W_STOCK_LIGHT",
				inArgIndexValueMap);
		return StrKit.toString(result.get("RES"));
	}

	public List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
		qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}

}
