package moredev.pdainfo.docmode.port.http;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

public class PdaShelfoperation implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		// TODO Auto-generated method stub
		String docNum = context.getRequest().getParameter("L_DOC_NUM");
		String type = context.getRequest().getParameter("LED_TYPE");
		String dataAuth = context.getRequest().getParameter("M_DATA_AUTH");
		Map<String, String> maps = null;
		// 备料亮灯
		if (type.equals("BACKUP_TURN_ON")) {
			maps = getLightUp(docNum, dataAuth);
			updateLightFlag(dataAuth, docNum, "Y", null, "DJ11");
		} else if (type.equals("BACKUP_TURN_OFF")) {
			// 备料灭灯
			maps = getLightUp(docNum, dataAuth);
			updateLightFlag(dataAuth, docNum, "N", null, "DJ11");
		}
		return Result.success(maps);
	}

	public Map<String, String> getLightUp(String docNum, String dataAuth) {
		Map<String, String> map = new HashMap<String, String>();
		List<WmsBackupMatCmd> cmdList = cmdList = getcmdList(docNum, dataAuth);

		String cmd = null;
		try {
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
				List<Map<String, String>> lackList = new ArrayList<Map<String, String>>();
				if (!lack.equals("")) { // 有缺料信息
					String repStr = lack.replaceAll("\\{", "");
					String[] spStr = repStr.split("}");// 有多少料缺料
					int sNum = spStr.length;
					for (int i = 0; i < sNum; i++) {
						String[] firLack = spStr[i].split(",");
						Map<String, String> lackMap = new HashMap<String, String>();
						lackMap.put("物料料号", firLack[0]);
						lackMap.put("需求数量", firLack[1]);
						lackMap.put("普通货架数量", firLack[2]);
						lackMap.put("电子货架数量", firLack[3]);
						lackMap.put("缺料数量", firLack[4]);
						lackList.add(lackMap);
					}
					if (!lightCmd.equals("")) { // 有命令
						com.more.led.executor.Shelfexecutor shelf = CommonMethod.getShelfexecutor();
						Boolean isTrue = shelf.Execute(lightCmd);
						map.put("RES", "OK:亮灯成功&缺料" + JsonKit.toJson(lackList));
					} else {
						map.put("RES", "NG:缺料&" + JsonKit.toJson(lackList));
					}
				} else {
					com.more.led.executor.Shelfexecutor shelf = CommonMethod.getShelfexecutor();
					Boolean isTrue = shelf.Execute(lightCmd);
					map.put("RES", "OK:亮灯成功");
				}
			} else {
				map.put("RES", "NG:未找到亮灯命令行");
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return map;
	}

	public List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
		qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}

	/**
	 * @Description: 修改出库物料信息
	 * @param outstockItem 出库单物料实体
	 * @return void
	 * @Author: wzy
	 * @ChangeLog: 2020-4-29 wzy 创建方法
	 */
	public void updateLightFlag(String dataAuth, String docNo, String lightFlag, String userId, String docType) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE  T_WMS_OUTSTOCK_DOC SET  EDIT_TIME= ? ,EDIT_USER = ?,LIGHT_FLAG=? "
				+ " WHERE DOC_NO=? AND DATA_AUTH=? AND DOC_TYPE=? ";
		daoSupport.executeSQL(updateSql,
				new Object[] { DateKit.currentTime(), userId, lightFlag, docNo, dataAuth, docType });
	}

	// 备料灭灯
	public Map<String, String> getLightOff(String docNum, String dataAuth) {
		Map<String, String> map = new HashMap<String, String>();
		List<WmsBackupMatCmd> cmdList = getcmdList(docNum, dataAuth);

		String cmd = null;
		if (cmdList != null && cmdList.size() > 0) {
			int num = cmdList.size();
			String offCmd = "";// 灭灯
			for (int i = 0; i < num; i++) {
				cmd = (String) cmdList.get(i).getCmd();
				if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
					String[] cmdStr = cmd.split("@@OFF");
					offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
				}
			}
			com.more.led.executor.Shelfexecutor shelf = CommonMethod.getShelfexecutor();
			Boolean isTrue = shelf.Execute(offCmd);
			map.put("RES", "OK:灭灯成功");
		} else {
			map.put("RES", "OK:灭灯成功");
		}

		return map;
	}

}
