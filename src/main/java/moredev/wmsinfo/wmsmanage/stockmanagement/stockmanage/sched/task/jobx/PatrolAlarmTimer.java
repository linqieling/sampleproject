
package moredev.wmsinfo.wmsmanage.stockmanagement.stockmanage.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.ipqcinspection.model.entity.QcWarningLog;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

/**
 *	SMT巡检对料
 * @author 林桂辉 2023-08-21
 */
public class PatrolAlarmTimer implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {

		String sql = "SELECT DISTINCT T.MO_NUMBER, T.MODEL_CODE_ID,T.AREA_ID, T.DATA_AUTH,T.DEPT_ID,T.CREATE_USER \r\n"
				+ "FROM T_CO_MATERIAL_ONLINE T  ";
		List<Map<String, Object>> onLineList = daoSupport.queryForMapList(sql);
		List<Map<String, Object>> timeList = null;
		if (onLineList.size() > 0) {
			for (int i = 0; i < onLineList.size(); i++) {
				String moNumber = StrKit.toString(onLineList.get(i).get("MO_NUMBER"));
				String areaId = StrKit.toString(onLineList.get(i).get("AREA_ID"));
				String modelCodeId = StrKit.toString(onLineList.get(i).get("MODEL_CODE_ID"));
				String dataAuth = StrKit.toString(onLineList.get(i).get("DATA_AUTH"));
				String deptId = StrKit.toString(onLineList.get(i).get("DEPT_ID"));
				String createUser = StrKit.toString(onLineList.get(i).get("CREATE_USER"));
				sql = "SELECT T1.DATA_AUTH,T1.QC_MODE,T1.QC_TYPE,T1.BEFORE_TIME,T1.AFTER_TIME,T2.BEGIN_TIME,"
						+ "T2.END_TIME,T1.IS_DEFAULT,T1.IS_TRANSFER\r\n" + "  FROM T_QM_SMT_QC_SETTING T3\r\n"
						+ "  LEFT JOIN T_QM_SMT_QC_SCHEME T1\r\n" + "    ON T3.SCHEME_ID = T1.ID\r\n"
						+ "  LEFT JOIN T_QM_SMT_QC_SCHEME_TIME T2\r\n" + "    ON T1.ID = T2.SCHEME_ID\r\n"
						+ " WHERE 1 = 1\r\n" + "   AND T3.MO_NUMBER = ?\r\n" + "   AND T1.DATA_AUTH = ?";
				timeList = daoSupport.queryForMapList(sql, moNumber, dataAuth);
				if (timeList.size() > 0) {
					patrolMatchMaterials(timeList, moNumber, areaId, modelCodeId, "1", dataAuth, deptId, createUser);
				}else {
					sql = "SELECT T1.DATA_AUTH,\r\n" + "       T1.QC_MODE,\r\n" + "       T1.QC_TYPE,\r\n"
							+ "       T1.BEFORE_TIME,\r\n" + "       T1.AFTER_TIME,\r\n" + "       T2.BEGIN_TIME,\r\n"
							+ "       T2.END_TIME,\r\n" + "       T1.IS_DEFAULT,T1.IS_TRANSFER\r\n"
							+ "  FROM T_QM_SMT_QC_SETTING T3\r\n" + "  LEFT JOIN T_QM_SMT_QC_SCHEME T1\r\n"
							+ "    ON T3.SCHEME_ID = T1.ID\r\n" + "  LEFT JOIN T_QM_SMT_QC_SCHEME_TIME T2\r\n"
							+ "    ON T1.ID = T2.SCHEME_ID\r\n" + " WHERE 1 = 1\r\n" + "   AND T3.AREA_ID = ?\r\n"
							+ "   AND T1.DATA_AUTH = ?\r\n";
					timeList = daoSupport.queryForMapList(sql, new Object[] { areaId, dataAuth });
					if (timeList.size()>0) {
						patrolMatchMaterials(timeList, moNumber, areaId, modelCodeId, "2", dataAuth,deptId,createUser);
					} else {
						sql = "SELECT T1.DATA_AUTH,\r\n" + "       T1.QC_MODE,\r\n" + "       T1.QC_TYPE,\r\n"
								+ "       T1.BEFORE_TIME,\r\n" + "       T1.AFTER_TIME,\r\n"
								+ "       T2.BEGIN_TIME,\r\n" + "       T2.END_TIME,\r\n"
								+ "       T1.IS_DEFAULT,T1.IS_TRANSFER\r\n" + "  FROM T_QM_SMT_QC_SETTING T3\r\n"
								+ "  LEFT JOIN T_QM_SMT_QC_SCHEME T1\r\n" + "    ON T3.SCHEME_ID = T1.ID\r\n"
								+ "  LEFT JOIN T_QM_SMT_QC_SCHEME_TIME T2\r\n" + "    ON T1.ID = T2.SCHEME_ID\r\n"
								+ " WHERE 1 = 1\r\n" + "   AND T3.MODULE_CODE_ID = ?\r\n" + "   AND T1.DATA_AUTH = ?\r\n";
						timeList =daoSupport.queryForMapList(sql, new Object[] { modelCodeId, dataAuth });
						if (timeList != null && !timeList.isEmpty()) {
							patrolMatchMaterials(timeList, moNumber, areaId, modelCodeId, "3", dataAuth,deptId,createUser);
						} else {
							sql = "SELECT T1.DATA_AUTH,T1.QC_MODE ,\r\n" + "       T1.QC_TYPE ,\r\n"
									+ "       T1.BEFORE_TIME ,\r\n" + "       T1.AFTER_TIME ,\r\n"
									+ "       T2.BEGIN_TIME ,\r\n" + "       T2.END_TIME ,\r\n"
									+ "       T1.IS_DEFAULT,T1.IS_TRANSFER\r\n" + "  FROM T_QM_SMT_QC_SCHEME T1\r\n"
									+ "  LEFT JOIN T_QM_SMT_QC_SCHEME_TIME T2\r\n" + "    ON T1.ID = T2.SCHEME_ID \r\n"
									+ " WHERE 1 = 1\r\n" + "   AND T1.IS_DEFAULT  = 'Y' AND T1.DATA_AUTH = ? ";
							timeList = daoSupport.queryForMapList(sql, new Object[] { dataAuth });
							if (timeList != null && !timeList.isEmpty()) {
								patrolMatchMaterials(timeList, moNumber, areaId, modelCodeId, "4", dataAuth,deptId,createUser);
							}
						}
					}
					
				}
			}

		}
	}

	private void patrolMatchMaterials(List<Map<String, Object>> timeList, String moNumber, String areaId,
			String modelCodeId, String setType, String dataAuth, String deptId, String createUser) {
		if (timeList.size() > 0) {
			String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
			String nowDate = DateKit.format(DateKit.currentTime(), "yyyy-MM-dd HH:mm");
			Date nowTime = DateKit.parse(nowDate, "yyyy-MM-dd HH:mm");
			String qiModel = StrKit.toString(timeList.get(0).get("QC_MODE"));
			String qiType = StrKit.toString(timeList.get(0).get("QC_TYPE"));
			String qiFlag = "2";
			String isTransfer = StrKit.toString(timeList.get(0).get("IS_TRANSFER"));
			int advAlarm = 0;
			int inputTime = 0;
			String qwlTYPE = "";// 报警类型（1-预警，2-报警）
			if (timeList.get(0).get("BEFORE_TIME") != null) {
				advAlarm = Integer.parseInt(StrKit.toString(timeList.get(0).get("BEFORE_TIME")));

			}
			if (timeList.get(0).get("AFTER_TIME") != null) {
				inputTime = Integer.parseInt(StrKit.toString(timeList.get(0).get("AFTER_TIME")));
			}
			if (StrKit.equals("1", setType)) {
				// 
				timeIntervalPatrol(timeList, moNumber, areaId, modelCodeId, setType, dataAuth, "2", null, deptId,
						createUser);
			} else 
//				if (StrKit.equals("2", setType)) 
				{
				// 投产后检
				String param = "";
				String sql = "";
				if (dbType.equals("pg")) {
					sql += " SELECT A.*\r\n" + "  FROM (SELECT T.MO_NUMBER,\r\n"
							+ "               T.PRODUCT_SIDE AS PROCESS_FACE,\r\n" + "               T.MODEL_CODE_ID,\r\n"
							+ "               T.AREA_ID,\r\n"
							+ "							 T2.IN_TIME + (coalesce(?, 0)||'MINUTE')::interval AS END_TIME\r\n"
							+ "          FROM T_WIP_TRACKING T2\r\n" + "          LEFT JOIN T_PM_MO_ONLINE T\r\n"
							+ "            ON T.MO_NUMBER = T2.MO_NUMBER\r\n"
							+ "           AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
							+ "         WHERE TO_CHAR(T2.IN_TIME + (coalesce(?, 0)||'MINUTE')::interval,\r\n"
							+ "                       'YYYY-MM-DD HH24:MI') = ?\r\n" + "           AND T.DATA_AUTH = ?";
				} else {
					sql += "SELECT A.*\r\n" + 
							"  FROM (SELECT T.MO_NUMBER,\r\n" + 
							"               T.PRODUCT_SIDE AS PROCESS_FACE,\r\n" + 
							"               T.MODEL_CODE_ID,\r\n" + 
							"               T.AREA_ID,\r\n" + 
							"               T2.IN_TIME + NUMTODSINTERVAL(?, 'MINUTE') AS END_TIME\r\n" + 
							"          FROM T_WIP_TRACKING T2\r\n" + 
							"          LEFT JOIN T_PM_MO_ONLINE T\r\n" + 
							"            ON T.MO_NUMBER = T2.MO_NUMBER\r\n" + 
							"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
							"         WHERE TO_CHAR(T2.IN_TIME + NUMTODSINTERVAL(?, 'MINUTE'),\r\n" + 
							"                       'YYYY-MM-DD HH24:MI') = ?\r\n" + 
							"           AND T.DATA_AUTH = ? ";
				}
				if ("1".equals(setType)) {
					// 制令单
					sql += " AND T.MO_NUMBER = ? ";
					param = moNumber;
				} else if ("2".equals(setType)) {
					// 线别
					sql += " AND T.AREA_ID = ? ";
					param = areaId;
				} else if ("3".equals(setType)) {
					// 产品料号
					sql += " AND T.MODEL_CODE_ID = ? ";
					param = modelCodeId;
				} else {
					// 默认
					sql += " AND T.MO_NUMBER = ? ";
					param = moNumber;
				}
				sql += " AND T.MO_NUMBER = ?        ORDER BY T2.IN_TIME ASC) A\r\n";
				if (dbType.equals("pg")) {
					sql += "    LIMIT 1";
				} else {
					sql += " WHERE ROWNUM = 1\r\n";
				}
				List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
				List<Map<String, Object>> tempList = null;
				List<Map<String, Object>> tempList2 = null;

				int tempInputTime = inputTime - advAlarm;
				if (advAlarm != 0) {
					// 预警
					tempList = daoSupport.queryForMapList(sql,
							new Object[] { tempInputTime, tempInputTime, nowDate, dataAuth, param ,moNumber});
					if (tempList != null && !tempList.isEmpty()) {
						list = tempList;
						qwlTYPE = "1";
					}
				}
				// 报警
				tempList2 = daoSupport.queryForMapList(sql,
						new Object[] { inputTime, inputTime, nowDate, dataAuth, param ,moNumber});
				if (tempList2 != null && !tempList2.isEmpty()) {
					list = tempList2;
					qwlTYPE = "2";
				}
				if (list != null && !list.isEmpty()) {
					int listSize = list.size();
					for (int i = 0; i < listSize; i++) {
						Date endTime = null;
						// Date endTime =
						// DateUtil.parseDate(StringUtils.toString(list.get(i).get("END_TIME")),
						// "yyyy-MM-dd HH:mm:ss");
						if (list.get(0).get("END_TIME") != null) {
							String tempStr = StrKit.toString(list.get(i).get("END_TIME"));
							Date d = new Date();
							System.out.println(d);
							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
							String dateNowStr = sdf.format(d);
							String timeNowStr = secToTime(StrKit.toInt(tempStr, 0));
							endTime = DateKit.parse(dateNowStr+" "+timeNowStr, "yyyy-MM-dd HH:mm:ss");
						}
						if ("2".equals(qiModel)) {
							// 抽检
							// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
							String alarmSql = "SELECT T1.MO_NUMBER    AS MO_NUMBER,\r\n" + 
									"       T1.PRODUCT_SIDE AS PROCESS_FACE,\r\n" + 
									"       T1.MODEL_CODE_ID   AS MODEL_CODE_ID,\r\n" + 
									"       T1.AREA_ID     AS AREA_ID,\r\n" + 
									"       T1.DEVICE_SEQ   AS DEVICE_SEQ,\r\n" + 
									"       T4.DEVICE_SN    AS DEVICE_SN,\r\n" + 
									"       T1.ITEM_CODE_ID,\r\n" + 
									"       T1.LOADPOINT,\r\n" + 
									"       T1.TABLE_NO,\r\n" + 
									"       T1.CHANEL_SN\r\n" + 
									"  FROM T_CO_MATERIAL_ONLINE T1\r\n" + 
									"  LEFT JOIN T_PM_DEVICE_ONLINE T3\r\n" + 
									"    ON T1.DEVICE_SEQ = (T3.DEVICE_SEQ || '') \r\n" + 
									"   AND T1.AREA_ID = T3.AREA_ID\r\n" + 
									"   AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
									"  LEFT JOIN T_CO_DEVICE T4\r\n" + 
									"    ON T3.DEVICE_ID = T4.ID\r\n" + 
									"  LEFT JOIN T_PM_MO_ONLINE T5\r\n" + 
									"    ON T1.MO_NUMBER = T5.MO_NUMBER\r\n" + 
									"   AND T1.DATA_AUTH = T5.DATA_AUTH\r\n" + 
									" WHERE NOT EXISTS\r\n" + 
									" (SELECT *\r\n" + 
									"          FROM T_QC_INSPE_LOG T2\r\n" + 
									"         WHERE T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
									"           AND T1.ITEM_CODE_ID = T2.ITEM_CODE_ID\r\n" + 
									"           AND T1.AREA_ID = T2.AREA_ID\r\n" + 
									"           AND T1.DEVICE_SEQ = T2.DEVICE_SEQ\r\n" + 
									"           AND T2.TASK_TIME < TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS')\r\n" + 
									"           AND T2.TASK_TIME > T5.ONLINE_TIME\r\n" + 
									"           AND T1.DATA_AUTH = T2.DATA_AUTH)\r\n" + 
//									"   AND T1.MO_NUMBER = ?\r\n" + 
									"   AND T1.PRODUCT_SIDE = ?\r\n" + 
//									"   AND T1.MODEL_CODE_ID = ?\r\n" + 
//									"   AND T1.AREA_ID = ?\r\n" + 
									"   AND T1.DATA_AUTH = ? AND T1.IS_LOAD ='Y'  AND T1.IS_SKIP ='N' ";
							if ("1".equals(setType)) {
								// 制令单
								alarmSql += " AND T1.MO_NUMBER = ? ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth,
										moNumber,deptId,createUser);
							} else if ("2".equals(setType)) {
								// 线别
								alarmSql += " AND T1.AREA_ID = ? ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth, areaId,deptId,createUser);
							} else if ("3".equals(setType)) {
								// 产品料号
								alarmSql += " AND T1.MODEL_CODE_ID = ? ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth,
										modelCodeId,deptId,createUser);
							} else {
								// 默认
								alarmSql += "AND 1=1 ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth, "",deptId,createUser);
							}
						} else if ("3".equals(qiModel)) {
							// 全检
							// /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
							String alarmSql = "SELECT T1.MO_NUMBER    AS MO_NUMBER,\r\n" + 
									"       T1.PRODUCT_SIDE AS PROCESS_FACE,\r\n" + 
									"       T1.MODEL_CODE_ID   AS MODEL_CODE_ID,\r\n" + 
									"       T1.AREA_ID     AS AREA_ID,\r\n" + 
									"       T1.DEVICE_SEQ   AS DEVICE_SEQ,\r\n" + 
									"       T4.DEVICE_SN    AS DEVICE_SN,\r\n" + 
									"       T1.ITEM_CODE_ID,\r\n" + 
									"       T1.LOADPOINT,\r\n" + 
									"       T1.TABLE_NO,\r\n" + 
									"       T1.CHANEL_SN\r\n" + 
									"  FROM T_CO_MATERIAL_ONLINE T1\r\n" + 
									"  LEFT JOIN T_PM_DEVICE_ONLINE T3\r\n" + 
									"    ON T1.DEVICE_SEQ = (T3.DEVICE_SEQ || '')\r\n" + 
									"   AND T1.AREA_ID = T3.AREA_ID\r\n" + 
									"  LEFT JOIN T_CO_DEVICE T4\r\n" + 
									"    ON T3.DEVICE_ID = T4.ID\r\n" + 
									"  LEFT JOIN T_PM_MO_ONLINE T5\r\n" + 
									"    ON T1.MO_NUMBER = T5.MO_NUMBER\r\n" + 
									"   AND T1.DATA_AUTH = T5.DATA_AUTH\r\n" + 
									" WHERE NOT EXISTS (SELECT *\r\n" + 
									"          FROM T_QC_INSPE_LOG T2\r\n" + 
									"         WHERE T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
									"           AND T1.TABLE_NO = T2.TABLE_NO\r\n" + 
									"           AND T1.LOADPOINT = T2.LOADPOINT\r\n" + 
									"           AND T1.CHANEL_SN = T2.CHANEL_NO\r\n" + 
									"           AND T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
									"           AND T1.ITEM_CODE_ID = T2.ITEM_CODE_ID\r\n" + 
									"           AND T1.AREA_ID = T2.AREA_ID\r\n" + 
									"           AND T1.DEVICE_SEQ = T2.DEVICE_SEQ\r\n" + 
									"           AND T2.TASK_TIME < TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS') \r\n" + 
									"           AND T2.TASK_TIME > T5.ONLINE_TIME)\r\n" + 
//									"   AND T1.MO_NUMBER = ?\r\n" + 
									"   AND T1.PRODUCT_SIDE = ?\r\n" + 
//									"   AND T1.MODEL_CODE_ID = ?\r\n" + 
//									"   AND T1.AREA_ID = ?\r\n" + 
									"   AND T1.DATA_AUTH = ? AND T1.IS_LOAD ='Y'  AND T1.IS_SKIP ='N' \r\n" ;
							if ("1".equals(setType)) {
								// 制令单
								alarmSql += " AND T1.MO_NUMBER = ? ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth,
										moNumber,deptId,createUser);
							} else if ("2".equals(setType)) {
								// 线别
								alarmSql += " AND T1.AREA_SN = ? ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth, areaId,deptId,createUser);
							} else if ("3".equals(setType)) {
								// 产品料号
								alarmSql += " AND T1.MODEL_CODE_ID = ? ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth,
										modelCodeId,deptId,createUser);
							} else {
								// 默认
								alarmSql += "AND 1=1 ";
								saveInfo("2", qwlTYPE, qiFlag, null, endTime, alarmSql, list.get(i), dataAuth, "",deptId,createUser);
							}
						}
					}
				}

			}
			
			if (StrKit.equals("Y", isTransfer)) {
				// 换班巡检,根据工厂日历生成巡检信息
				qiFlag = "1";
				// 车间下的工厂日历,没有取组织机构的
				List<Map<String, Object>> transferTimeList = null;
				String sql = "";
				sql = "SELECT T.WORK_BEGIN BEGIN_TINE, T.WORK_END END_TIME,T4.AREA_SN,T4.ID,T.DATA_AUTH\r\n" + 
						"  FROM T_CO_CALENDAR_WORKTIME T\r\n" + 
						"  LEFT JOIN T_CO_CALENDAR T2\r\n" + 
						"    ON T.CALENDAR_ID = T2.ID\r\n" + 
						"  LEFT JOIN T_CO_CALENDAR_LINE T3\r\n" + 
						"    ON T2.ID = T3.CALENDAR_ID\r\n" + 
						"  LEFT JOIN T_CO_AREA T4\r\n" + 
						"    ON T3.AREA_SN=T4.AREA_SN\r\n" + 
						"    AND T3.DATA_AUTH=T4.DATA_AUTH\r\n" + 
						" WHERE ?  BETWEEN T2.START_DATE AND T2.END_DATE\r\n" + 
						"   AND T4.ID = ?\r\n" + 
						"   AND T.DATA_AUTH = ? ";
				transferTimeList = daoSupport.queryForMapList(sql, new Object[] { new Date(), areaId, dataAuth });
				if (transferTimeList != null && !transferTimeList.isEmpty()) {
					timeIntervalPatrol(timeList, moNumber, areaId, modelCodeId, setType, dataAuth, "1", transferTimeList,deptId,createUser);
				} else {
					 String PARENT_ID="";
					 CoArea coArea = daoSupport.find(areaId,CoArea.class);
					 if (coArea != null) {
						 PARENT_ID=coArea.getParentId();
					 }
						sql = "SELECT T.WORK_BEGIN BEGIN_TINE, T.WORK_END END_TIME,T4.AREA_SN,T4.ID,T.DATA_AUTH\r\n" + 
								"  FROM T_CO_CALENDAR_WORKTIME T\r\n" + 
								"  LEFT JOIN T_CO_CALENDAR T2\r\n" + 
								"    ON T.CALENDAR_ID = T2.ID\r\n" + 
								"  LEFT JOIN T_CO_CALENDAR_LINE T3\r\n" + 
								"    ON T2.ID = T3.CALENDAR_ID\r\n" + 
								"  LEFT JOIN T_CO_AREA T4\r\n" + 
								"    ON T3.AREA_SN=T4.AREA_SN\r\n" + 
								"    AND T3.DATA_AUTH=T4.DATA_AUTH\r\n" + 
								" WHERE ?  BETWEEN T2.START_DATE AND T2.END_DATE\r\n" + 
								"   AND T4.ID = ?\r\n" + 
								"   AND T.DATA_AUTH = ? ";
						transferTimeList = daoSupport.queryForMapList(sql, new Object[] { new Date(), PARENT_ID, dataAuth });	
				    if(transferTimeList != null && !transferTimeList.isEmpty()) {
				    	timeIntervalPatrol(timeList, moNumber, areaId, modelCodeId, setType, dataAuth, "1", transferTimeList,deptId,createUser);					
					}else {
						sql = "SELECT T.WORK_BEGIN BEGIN_TINE, T.WORK_END END_TIME\r\n"
								+ "  FROM T_CO_CALENDAR_WORKTIME T\r\n" + "  LEFT JOIN T_CO_CALENDAR T2\r\n"
								+ "    ON T.CALENDAR_ID = T2.ID\r\n" + "  LEFT JOIN T_CO_CALENDAR_LINE T3\r\n"
								+ "    ON T2.ID = T3.CALENDAR_ID\r\n" + " WHERE ? BETWEEN T2.START_DATE AND T2.END_DATE\r\n"
								+ "   AND T2.IS_DEFAULT = 'Y'\r\n" + "   AND T.DATA_AUTH = ?\r\n";
						transferTimeList = daoSupport.queryForMapList(sql, new Object[] { new Date(), dataAuth });
						if (transferTimeList != null && !transferTimeList.isEmpty()) {
							timeIntervalPatrol(timeList, moNumber, areaId, modelCodeId, setType, dataAuth, "1",
									transferTimeList,deptId,createUser);
						}
					}
					
				}
			}

		}

	}

	private void timeIntervalPatrol(List<Map<String, Object>> timeList, String moNumber, String areaId,
			String modelCodeId, String setType, String dataAuth, String qiFlag,
			List<Map<String, Object>> transferTimeList, String deptId, String createUser) {
		// TODO Auto-generated method stub
		String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
		Date startTime = null;
		Date endTime = null;
		Date nowTime = DateKit.currentTime();
		String qiModel = StrKit.toString(timeList.get(0).get("QC_MODE"));
		int advAlarm = 0;
		int inputTime = 0;
		// 报警类型（1-预警，2-报警）
		String qwlTYPE = "";

		if (timeList.get(0).get("BEFORE_TIME") != null) {
			advAlarm = Integer.parseInt(StrKit.toString(timeList.get(0).get("BEFORE_TIME")));

		}
		if (timeList.get(0).get("AFTER_TIME") != null) {
			inputTime = Integer.parseInt(StrKit.toString(timeList.get(0).get("AFTER_TIME")));
		}
		List<Map<String, Object>> tempTimeList = null;
		int timeListSize = 0;
		if ("2".equals(qiFlag)) {
			// 时段巡检
			tempTimeList = timeList;
			timeListSize = timeList.size();
		} else if ("1".equals(qiFlag)) {
			// 换班巡检
			tempTimeList = transferTimeList;
			timeListSize = transferTimeList.size();
		}
		for (int i = 0; i < timeListSize; i++) {
			if (tempTimeList.get(0).get("END_TIME") != null) {
				String tempStr = StrKit.toString(tempTimeList.get(i).get("END_TIME"));
				Date d = new Date();
				System.out.println(d);
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				String dateNowStr = sdf.format(d);
				String timeNowStr = secToTime(StrKit.toInt(tempStr, 0));
				endTime = DateKit.parse(dateNowStr+" "+timeNowStr, "yyyy-MM-dd HH:mm:ss");
			}
			if (tempTimeList.get(0).get("BEGIN_TIME") != null) {
				String tempStr = StrKit.toString(tempTimeList.get(i).get("BEGIN_TIME"));
				Date d = new Date();
				System.out.println(d);
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				String dateNowStr = sdf.format(d);
				String timeNowStr = secToTime(StrKit.toInt(tempStr, 0));
				startTime = DateKit.parse(dateNowStr+" "+timeNowStr, "yyyy-MM-dd HH:mm:ss");
			}
			if (StrKit.equals("2", qiModel)||StrKit.equals("3", qiModel)) {
				String alarmSql = "SELECT T1.MO_NUMBER    AS MO_NUMBER,\r\n"
						+ "       T1.PRODUCT_SIDE AS PROCESS_FACE,\r\n"
						+ "       T1.MODEL_CODE_ID   AS MODEL_CODE_ID,\r\n" + "       T1.AREA_ID      AS AREA_ID,\r\n"
						+ "       T1.DEVICE_SEQ   AS DEVICE_SEQ,\r\n" + "       T4.DEVICE_SN    AS DEVICE_SN,\r\n"
						+ "       T1.ITEM_CODE_ID,\r\n" + "       T1.LOADPOINT,\r\n" + "       T1.TABLE_NO,\r\n"
						+ "       T1.CHANEL_SN\r\n" + "  FROM T_CO_MATERIAL_ONLINE T1\r\n"
						+ "  LEFT JOIN T_PM_DEVICE_ONLINE T3\r\n" + "    ON T1.DEVICE_SEQ = (T3.DEVICE_SEQ || '')\r\n"
						+ "   AND T1.AREA_ID = T3.AREA_ID\r\n" + "  LEFT JOIN T_CO_DEVICE T4\r\n"
						+ "    ON T3.DEVICE_ID = T4.ID\r\n" + "  LEFT JOIN T_PM_MO_ONLINE T5\r\n"
						+ "    ON T1.MO_NUMBER = T5.MO_NUMBER\r\n" + "   AND T1.DATA_AUTH = T5.DATA_AUTH\r\n"
						+ " WHERE NOT EXISTS  (SELECT * FROM T_QC_INSPE_LOG T2 WHERE 1=1 ";
				if (dbType.equals("pg")) {
					alarmSql += "AND T1.MO_NUMBER = T2.MO_NUMBER\r\n"
							+ "           AND T1.DATA_AUTH = T2.DATA_AUTH "
							+ "AND T2.TASK_TIME >=to_timestamp(?,'yyyy-MM-dd HH24:MI:SS')\r\n" + 
							"           AND T2.TASK_TIME < to_timestamp(?,'yyyy-MM-dd HH24:MI:SS')"
							+ ")\r\n" + "   AND T1.DATA_AUTH = ? \r\n" + 
									" AND T1.IS_LOAD ='Y'  AND T1.IS_SKIP ='N' ";
				}else {
					alarmSql += "AND T1.MO_NUMBER = T2.MO_NUMBER\r\n"
							+ "           AND T1.DATA_AUTH = T2.DATA_AUTH "
							+ "AND T2.TASK_TIME >=to_date(?,'yyyy-MM-dd HH24:MI:SS')\r\n" + 
							"           AND T2.TASK_TIME < to_date(?,'yyyy-MM-dd HH24:MI:SS')"
							+ ")\r\n" + "   AND T1.DATA_AUTH = ? \r\n" + 
									" AND T1.IS_LOAD ='Y'  AND T1.IS_SKIP ='N' ";
				}		
				String tosql=""; //作用是 判断是否在预警信息里面
				String qmSql=""; //作用是  判断是否在巡检对料记录里面
				if ("1".equals(setType)) {
					// 制令单
					alarmSql += " AND T1.MO_NUMBER = ? ";
					tosql= " AND T.MO_NUMBER = ? ";
					qmSql =" AND T.MO_NUMBER = ? ";
					compareTime(advAlarm, qwlTYPE, qiFlag, startTime, endTime, nowTime, alarmSql, dataAuth, moNumber,
							deptId, createUser,tosql,qmSql);
				} else if ("2".equals(setType)) {
					// 线别
					alarmSql += " AND T1.AREA_ID = ? ";
					tosql= " AND T.AREA_ID = ? ";
					qmSql =" AND T.AREA_ID = ? ";
					compareTime(advAlarm, qwlTYPE, qiFlag, startTime, endTime, nowTime, alarmSql, dataAuth, areaId,
							deptId, createUser,tosql,qmSql);
				} else if ("3".equals(setType)) {
					// 产品料号
					alarmSql += " AND T1.MODEL_CODE_ID = ? ";
					tosql= " AND T.MODEL_CODE_ID = ? ";
					qmSql =" AND 1=1 ";
					compareTime(advAlarm, qwlTYPE, qiFlag, startTime, endTime, nowTime, alarmSql, dataAuth, modelCodeId,
							deptId, createUser,tosql,qmSql);
				} else {
					// 默认
					alarmSql += " AND 1=1 ";
					tosql =" AND 1=1";
					qmSql =" AND 1=1 ";
					compareTime(advAlarm, qwlTYPE, qiFlag, startTime, endTime, nowTime, alarmSql, dataAuth, "", deptId,
							createUser,tosql,qmSql);
				}
			}
		}
	}

	private void compareTime(int advAlarm, String qwlTYPE, String qiFlag, Date startTime, Date endTime, Date nowTime,
			String alarmSql, String dataAuth, String param, String deptId, String createUser,String toSql,String qmSql) {
		// TODO Auto-generated method stu
		String starTimeStr = DateKit.format(startTime, "yyyy-MM-dd HH:mm:ss");
		String endTimeStr = DateKit.format(endTime, "yyyy-MM-dd HH:mm:ss");
		String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql ="";
		if (dbType.equals("pg")) {
			sql ="select count(*) from T_QC_WARNING_LOG T where T.Create_Time >= to_timestamp(?, 'yyyy-MM-dd HH24:MI:SS')\r\n" + 
					"  AND T.Create_Time < to_timestamp(?, 'yyyy-MM-dd HH24:MI:SS') "+ toSql;
		}else {
			sql ="select count(*) from T_QC_WARNING_LOG T where T.Create_Time >= to_date(?, 'yyyy-MM-dd HH24:MI:SS')\r\n" + 
					"  AND T.Create_Time < to_date(?, 'yyyy-MM-dd HH24:MI:SS')  "+ toSql;
		}
		int qCcount =ServiceFacade.getDaoSupport().queryForInt(sql,starTimeStr,endTimeStr,param);
		String sql1="";
		if (dbType.equals("pg")) {
			sql1 ="select count(*) from T_QC_INSPE_LOG T where  STATUS='1' AND T.Create_Time >= to_timestamp(?, 'yyyy-MM-dd HH24:MI:SS')\r\n" + 
					"  AND T.Create_Time < to_timestamp(?, 'yyyy-MM-dd HH24:MI:SS') "+ qmSql;
		}else {
			sql1 ="select count(*) from T_QC_INSPE_LOG T where STATUS='1' AND T.Create_Time >= to_date(?, 'yyyy-MM-dd HH24:MI:SS')\r\n" + 
					"  AND T.Create_Time < to_date(?, 'yyyy-MM-dd HH24:MI:SS')  "+ qmSql;
		}
		int inspeCount =0;
		//如果生产过预警，不会在生成了
		if (advAlarm != 0) {// 预警
			//提前预警时间
			Date tempTime = new Date(startTime.getTime() - 60000 * advAlarm);
			String tempTimeStr = DateKit.format(tempTime, "yyyy-MM-dd HH:mm:ss");			
			//查询 提前预警时间到开始时间有没生成过预警信息 0没有生成 大于1 生成过
			int qcCount1 =ServiceFacade.getDaoSupport().queryForInt(sql,tempTimeStr,starTimeStr,param);
			//如果是
			inspeCount =ServiceFacade.getDaoSupport().queryForInt(sql1,tempTimeStr,endTimeStr,param);
			if (qcCount1 ==0) {
				if(nowTime.getTime()>=tempTime.getTime()&& nowTime.getTime()<startTime.getTime()) {
					//生成预警信息
					qwlTYPE = "1";// 预警
					saveInfo("1", qwlTYPE, qiFlag, startTime, tempTime, alarmSql, null, dataAuth, param, deptId,
							createUser);
				}
			}
			
		}
		//inspeCount 是否有巡检对料记录 没有才生成预警
		if(inspeCount == 0) {
			//查询 开始时间到结束时间有没生成过预警信息 0没有生成 大于1 生成过
			if (qCcount == 0) {
				// 报警
				if (nowTime.getTime()>=startTime.getTime()&& nowTime.getTime()<endTime.getTime()) {
					qwlTYPE = "2";// 报警
					saveInfo("1", qwlTYPE, qiFlag, startTime, endTime, alarmSql, null, dataAuth, param, deptId, createUser);
				}
			
			}
		}	
	}

	private void saveInfo(String type, String qwlTYPE, String qiFlag, Date startTime, Date endTime, String sql,
			Map<String, Object> infoMap, String dataAuth, String param, String deptId, String createUser) {
		// TODO Auto-generated method stub
		// 预警或报警
		// 获取未巡检的记录
		List<Map<String, Object>> list = null;
		String starTimeStr;
		String endTimeStr;
		if ("1".equals(type)) {
			// 时段

			starTimeStr = DateKit.format(startTime, "yyyy-MM-dd HH:mm:ss");
			endTimeStr = DateKit.format(endTime, "yyyy-MM-dd HH:mm:ss");
			if (!"".equals(param)) {
				list = daoSupport.queryForMapList(sql,starTimeStr,endTimeStr,dataAuth, param);
			} else {
				list = daoSupport.queryForMapList(sql,starTimeStr,endTimeStr,dataAuth);
			}
		} else {
			// 投产
			endTimeStr = DateKit.format(endTime, "yyyy-MM-dd HH:mm:ss");
			if (!"".equals(param)) {
				list = daoSupport.queryForMapList(sql, endTimeStr,
						infoMap.get("PROCESS_FACE"), dataAuth,
						param);
			} else {
				list = daoSupport.queryForMapList(sql, new Object[] { endTimeStr,
						infoMap.get("PROCESS_FACE"), dataAuth });
			}
		}
		if (list != null && !list.isEmpty()) {
			int listSize = list.size();
			for (int i = 0; i < listSize; i++) {
				// 保存巡检报警信息
				QcWarningLog qcWarningLog = new QcWarningLog();
				qcWarningLog.setId(IdKit.getSortedID());
				qcWarningLog.setDataAuth(dataAuth);
				qcWarningLog.setDeptId(deptId);
				qcWarningLog.setCreateTime(DateKit.currentTime());
				qcWarningLog.setCreateUser(createUser);
				qcWarningLog.setEvent(qiFlag);
				qcWarningLog.setStatus("Y");
				qcWarningLog.setAlarmType(qwlTYPE);
				qcWarningLog.setAlarmTime(DateKit.currentTime());
				qcWarningLog.setMoNumber(StrKit.toString(list.get(i).get("MO_NUMBER")));
				qcWarningLog.setAreaId(StrKit.toString(list.get(i).get("AREA_ID")));
				qcWarningLog.setModelCodeId(StrKit.toString(list.get(i).get("MODEL_CODE_ID")));
				qcWarningLog.setItemCodeId(StrKit.toString(list.get(i).get("ITEM_CODE_ID")));
				// 加工面(0:单面，1:正面，2:反面，3:阴阳面)
				qcWarningLog.setProductSide(StrKit.toString(list.get(i).get("PROCESS_FACE")));
				qcWarningLog.setContent("巡检未完成");
				// 预警内容
				qcWarningLog.setDeviceSn(StrKit.toString(list.get(i).get("DEVICE_SN")));
				qcWarningLog.setDeviceSeq(new BigDecimal(StrKit.toString(list.get(i).get("DEVICE_SEQ"))));
				qcWarningLog.setLoadpoint(StrKit.toString(list.get(i).get("LOADPOINT")));
				qcWarningLog.setTableNo(StrKit.toString(list.get(i).get("TABLE_NO")));
				qcWarningLog.setChanelSn(StrKit.toString(list.get(i).get("CHANEL_SN")));
				daoSupport.insert(qcWarningLog);
			}
		}
	}
	
	public static String secToTime(int time) {
        String timeStr = null;
        int hour = 0;
        int minute = 0;
        int second = 0;
        if (time <= 0)
            return "00:00:00";
        else {
            minute = time / 60;
            if (minute < 60) {
                second = time % 60;
                timeStr = unitFormat(minute) + ":" + unitFormat(second);
            } else {
                hour = minute / 60;
                if (hour > 99)
                    return "99:59:59";
                minute = minute % 60;
                second = time - hour * 3600 - minute * 60;
                timeStr = unitFormat(hour) + ":" + unitFormat(minute) + ":" + unitFormat(second);
            }
        }
        return timeStr;
       
    }
	 public static String unitFormat(int i) {
	        String retStr = null;
	        if (i >= 0 && i < 10)
	            retStr = "0" + Integer.toString(i);
	        else
	            retStr = "" + i;
	        return retStr;
	    }
}
