package moredev.wmsinfo.wmsmanage.allot.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.wmsinfo.wmsmanage.allot.dao.AllotDao;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;

/**
 * @Title 调拨界面service层
 * @Description 调拨界面service层
 * @ClassName AllotService
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-1-13 wzy 创建类
 */
@Service
public class AllotService {

	/**
	 * 
	 * @MethodName: getTransferInAuth
	 * @Description: 获取调入组织机构信息
	 * @author wzy
	 * @param map
	 * @param principal 用户信息
	 * @return Object
	 * @date 2022-1-13
	 */
	public Object getTransferInAuth(UserPrincipal principal, Map<String, Object> map) {
		AllotDao allotDao = new AllotDao();
		String dataAuth = principal.getDataAuth();
		if (StrKit.isNotBlank(map.get("id"))) {
			WmsAllotDoc allotDoc = ServiceFacade.getDaoSupport().find(StrKit.toString(map.get("id")),
					WmsAllotDoc.class);
			dataAuth = allotDoc.getDataAuth();
		}

		return Result.success(allotDao.getTransferInAuth(StrKit.toString(map.get("docType")), dataAuth));
	}

	public Object getcallInWhCode(UserPrincipal principal, Map<String, Object> map) {
		// TODO Auto-generated method stub
		AllotDao allotDao = new AllotDao();
		String isBadAllot = StrKit.toString(map.get("isBadAllot"));
		String dataAuthIn = StrKit.toString(map.get("dataAuthIn"));
		if (StrKit.isBlank(dataAuthIn)) {
			dataAuthIn = principal.getDataAuth();
		}
		List<SelectorDataSourceVo> list = allotDao.getcallInWhCode(StrKit.equals("Y", isBadAllot) ? "2" : "", "1",
				dataAuthIn);
		return Result.success(list);
	}

	public Object checkLightDoc(String dataAuth, String docNoId, String type, String loginName, String locale,
			String userId) {
		// TODO Auto-generated method stub
		Map<String, Object> resMap = new HashMap<String, Object>();
		WmsAllotDoc outstockDoc = ServiceFacade.getDaoSupport().find(docNoId, WmsAllotDoc.class);
		dataAuth = outstockDoc.getDataAuth();
		if (StrKit.equals(outstockDoc.getDocStatus(), "3")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据已关结", "default_module"));
		}
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String res = this.light(dataAuth, outstockDoc.getDocNo(), null, type, loginName, locale);
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(res);
			}
			resMap = ExecuteLightUp(outstockDoc.getDocNo(), dataAuth, userId, type);
			transactionManager.commit(status);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}

		return Result.success(resMap);
	}

	public Object getLightLackInfo(String id) {
		// TODO Auto-generated method stub
		WmsAllotDoc outstockDoc = ServiceFacade.getDaoSupport().find(id, WmsAllotDoc.class);
		String docNum = outstockDoc.getDocNo();
		String dataAuth = outstockDoc.getDataAuth();
		AllotDao allotDao = new AllotDao();
		List<WmsBackupMatCmd> cmdList = allotDao.getcmdList(docNum, dataAuth);
		String cmd = null;
		List<Map<String, String>> lackList = new ArrayList<Map<String, String>>();
		if (cmdList != null && cmdList.size() > 0) {
			int num = cmdList.size();
			String lack = "";// 缺料信息
			for (int i = 0; i < num; i++) {
				cmd = (String) cmdList.get(i).getCmd();
				if (cmd.indexOf("@@LACK") != -1) { // 有缺料信息
					String[] cmdStr = cmd.split("@@LACK");
					lack += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
				}
			}
			String repStr = lack.replaceAll("\\{", "");
			String[] spStr = repStr.split("}");// 有多少料缺料
			int sNum = spStr.length;
			for (int i = 0; i < sNum; i++) {
				String[] firLack = spStr[i].split(",");
				Map<String, String> map = new HashMap<String, String>();
				CoItem coItem = allotDao.getCoItem(firLack[0]);
				map.put("itemCode", coItem.getItemCode());
				map.put("needNum", firLack[1]);
				map.put("eleNum", firLack[2]);
				map.put("comNum", firLack[3]);
				map.put("lackNum", firLack[4]);
				lackList.add(map);
			}
		}
		return Result.success(lackList);
	}

	/**
	 * 
	 * 根据单据号和组织机构 获取单据亮灯的命令信息
	 * 
	 * @param docNo       单据号
	 * @param dataAuth    组织机构
	 * @param modelAction
	 */
	private Map<String, Object> ExecuteLightUp(String docNo, String dataAuth, String userId, String type) {
		// TODO Auto-generated method stub
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			AllotDao allotDao = new AllotDao();
			List<WmsBackupMatCmd> cmdList = allotDao.getcmdList(docNo, dataAuth);

			allotDao.updateLightFlag(dataAuth, docNo, "Y", userId);
			String cmd = null;
			if (cmdList != null && cmdList.size() > 0) {
				int num = cmdList.size();
				String offCmd = "";// 灭灯
				String ligCmd = "";// 亮灯
				String flaCmd = "";// 闪灯
				String lack = "";// 缺料信息
				for (int i = 0; i < num; i++) {
					cmd = (String) cmdList.get(i).getCmd();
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
					if (cmd.indexOf("@@LACK") != -1) { // 有缺料信息
						String[] cmdStr = cmd.split("@@LACK");
						lack += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
					}
				}
				String lightCmd = offCmd + ligCmd + flaCmd;
				if (!lack.equals("")) { // 有缺料信息
					// if (!lightCmd.equals("")) { // 有命令
					allotDao.updateLightFlag(dataAuth, docNo, "N", userId);
					map.put("returnMsg", "materialShortage");
				} else {
					if (StrKit.equals(type, "15")) {
						allotDao.updateLightFlag(dataAuth, docNo, "N", userId);
					}
					map.put("returnMsg", "addSucc");
					String alertMsg = getLightResMsg(type);
					map.put("msg", alertMsg);
				}
				com.more.led.executor.Shelfexecutor shelf = new com.more.led.executor.Shelfexecutor();
				Boolean isTrue = shelf.Execute(lightCmd);
			} else {
				map.put("returnMsg", "materialPreparation");
				map.put("msg", ServiceFacade.getMessageSource().getProText("无备料信息", "default_module"));
			}

		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		return map;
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
		AllotDao allotDao = new AllotDao();
		return allotDao.light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null, itemCodeId,
				loginName, mLang);
	}

	private String getLightResMsg(String type) {
		String msg = "";
		switch (type) {
		case "27":
			msg = ServiceFacade.getMessageSource().getProText("亮灯成功", "default_module");
			break;
		case "15":
			msg = ServiceFacade.getMessageSource().getProText("灭灯成功", "default_module");
			break;
		default:
			break;
		}
		return msg;
	}

}
