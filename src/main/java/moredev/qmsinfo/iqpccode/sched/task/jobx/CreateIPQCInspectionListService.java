
package moredev.qmsinfo.iqpccode.sched.task.jobx;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.util.log.BussLogger;

import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDoc;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDocItem;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcSchemeItem;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcSchemeTime;
import net.bytebuddy.asm.Advice.This;

/**
 *
 * @author 林桂辉 2023-02-22
 */
public class CreateIPQCInspectionListService implements Job {
	private Logger logging = LoggerFactory.getLogger(This.class);

	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// TODO

		try {
			// 数据库类型
			String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
			// 查找启用的IPQC巡检方案信息
			String sqlScheme = "SELECT T1.ID, \r\n" + "       T1.CREATE_USER, \r\n" + "       T1.DATA_AUTH, \r\n"
					+ "       T1.DEPT_ID,\r\n" + "       T1.SCHEME_NAME, \r\n" + "       T1.AREA_SN, \r\n"
					+ "       T1.AREA_TYPE,\r\n" + "       T1.RULE_ID, \r\n" + "       T1.MODEL_CODE_ID\r\n"
					+ "  FROM T_QM_IPQC_SCHEME T1 \r\n" + " WHERE T1.DATA_AUTH IN  \r\n"
					+ " (SELECT DATA_AUTH FROM T_SYS_PARAMETER_INI WHERE VR_CLASS = 'QM003' AND VR_VALUE = '1') \r\n"
					+ "   AND T1.STATUS = '1' ";
			// 查出IPQC巡检方案数据
			List<Map<String, Object>> qmIpqcSchemeList = ServiceFacade.getDaoSupport().queryForMapList(sqlScheme);
			if (qmIpqcSchemeList.size() > 0) {
				for (int i = 0; i < qmIpqcSchemeList.size(); i++) {
					Map<String, Object> map = qmIpqcSchemeList.get(i);
					String schemeId = StrKit.toString(map.get("ID"));
					String createUser = StrKit.toString(map.get("CREATE_USER"));
					String dataAuth = StrKit.toString(map.get("DATA_AUTH"));
					String deptId = StrKit.toString(map.get("DEPT_ID"));
					String ararSn = StrKit.toString(map.get("AREA_SN"));
					String areaType = StrKit.toString(map.get("AREA_TYPE"));
					String ruleId = StrKit.toString(map.get("RULE_ID"));
					String modelCodeId = StrKit.toString(map.get("MODEL_CODE_ID"));
					String docNo = "";
					// 生成IPQC检验单号
					GetSnService getSnService = new GetSnService();
					Map mMap = getSnService.getSnByConfigureId(ruleId, "", "", createUser, dataAuth);
					if ((boolean) mMap.get("res")) {
						List tempList = (List) mMap.get("list");
						docNo = tempList.get(0).toString();
					}
					if (docNo.equals("") || docNo.substring(0, 2).equals("NG")) {
						docNo = getSnService.getIPQCDocNum("DJ22", "", createUser, dataAuth);
					}
					if (docNo.equals("") || docNo.substring(0, 2).equals("NG")) {
						BussLogger.productError(this.getClass(), "生成巡检单号失败，" + docNo);
						continue;
					}
					// 当前时间
					Date currentTime = DateKit.currentTime();
					String onlineMoNumbercountSql = "";
					// 校验是否投产上线制令单 0 车间 1 线体 2 工作中心
					// 车间是查找所有符合线体的 线体找自己 工作中心找他的对应的线体
					if (StrKit.equals("0", areaType)) {
							onlineMoNumbercountSql = "SELECT COUNT(*) FROM T_PM_MO_ONLINE T\r\n" + 
									"  LEFT JOIN T_CO_AREA T1\r\n" + 
									"    ON T.AREA_ID = T1.ID\r\n" + 
									"  LEFT JOIN T_PM_MO_BASE T2\r\n" + 
									"  ON T.MO_NUMBER =T2.MO_NUMBER\r\n" + 
									"  AND T.DATA_AUTH=T2.DATA_AUTH\r\n" + 
									" WHERE T.MODEL_CODE_ID = ?\r\n" + 
									"   AND T1.PARENT_SN = ?\r\n" + 
									"   AND T2.STATUS = '2'\r\n" + 
									"   AND T.DATA_AUTH = ?";
					} else if (StrKit.equals("1", areaType)) { 
							onlineMoNumbercountSql = "SELECT COUNT(*) FROM T_PM_MO_ONLINE T\r\n" + 
									"  LEFT JOIN T_CO_AREA T1\r\n" + 
									"    ON T.AREA_ID = T1.ID\r\n" + 
									"  LEFT JOIN T_PM_MO_BASE T2\r\n" + 
									"  ON T.MO_NUMBER =T2.MO_NUMBER\r\n" + 
									"  AND T.DATA_AUTH=T2.DATA_AUTH\r\n" + 
									" WHERE T.MODEL_CODE_ID = ?\r\n" + 
									"   AND T1.AREA_SN = ?\r\n" + 
									"   AND T2.STATUS = '2'\r\n" + 
									"   AND T.DATA_AUTH = ?";

					}else if (StrKit.equals("2", areaType)) {
						onlineMoNumbercountSql="SELECT COUNT(*) FROM T_PM_MO_ONLINE T \r\n" + 
								"                    LEFT JOIN T_CO_AREA T1 \r\n" + 
								"                      ON T.AREA_ID = T1.ID \r\n" + 
								"                    LEFT JOIN T_PM_MO_BASE T2 \r\n" + 
								"                    ON T.MO_NUMBER =T2.MO_NUMBER \r\n" + 
								"                    AND T.DATA_AUTH=T2.DATA_AUTH \r\n" + 
								"                   WHERE T.MODEL_CODE_ID = ?\r\n" + 
								"                     AND T1.AREA_SN = (SELECT A.PARENT_SN FROM T_CO_AREA A WHERE A.AREA_SN=? AND A.DATA_AUTH=T.DATA_AUTH)\r\n" + 
								"                     AND T2.STATUS = '2' \r\n" + 
								"                     AND T.DATA_AUTH = ?";
					}
					int onlineMoNumbercount = ServiceFacade.getDaoSupport().queryForInt(onlineMoNumbercountSql,
							modelCodeId, ararSn, dataAuth);
					if (onlineMoNumbercount > 0) {
						// 获取方案的时间段信息
						IWrapper<QmIpqcSchemeTime> schemeTiemWrapper = WrapperBuilder.create(QmIpqcSchemeTime.class);
						schemeTiemWrapper.eq(QmIpqcSchemeTime::getSchemeId, schemeId);
						List<QmIpqcSchemeTime> qmIpqcSchemeTimes = ServiceFacade.getDaoSupport()
								.queryForBeanList(schemeTiemWrapper);
						if (qmIpqcSchemeList.size() > 0) {
							for (int j = 0; j < qmIpqcSchemeTimes.size(); j++) {
								QmIpqcSchemeTime qmIpqcSchemeTime = qmIpqcSchemeTimes.get(j);
								BigDecimal beginTime = qmIpqcSchemeTime.getBeginTime();
								BigDecimal endTime = qmIpqcSchemeTime.getEndTime();
								int result = beginTime.compareTo(endTime);
								SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
								String dateNowStr = sdf.format(currentTime);
								Date beginTime1 = DateKit.currentTime();
								Date endTime1 = DateKit.currentTime();
								// 开始时间大于结束时间 说明跨天了
								if (result > 0) {
									Calendar calendar = Calendar.getInstance();
									beginTime1 = DateKit.parse(dateNowStr + " " + secToTime(beginTime.intValue()),
											"yyyy-MM-dd HH:mm:ss");
									endTime1 = DateKit.parse(dateNowStr + " " + secToTime(endTime.intValue()),
											"yyyy-MM-dd HH:mm:ss");
									calendar.setTime(endTime1);
									calendar.add(Calendar.DAY_OF_YEAR, 1);
									endTime1 = calendar.getTime();
								} else {
									beginTime1 = DateKit.parse(dateNowStr + " " + secToTime(beginTime.intValue()),
											"yyyy-MM-dd HH:mm:ss");
									endTime1 = DateKit.parse(dateNowStr + " " + secToTime(endTime.intValue()),
											"yyyy-MM-dd HH:mm:ss");
								}
								String beginTimeStr = DateKit.format(beginTime1, "yyyy-MM-dd HH:mm:ss");
								String endTimeStr = DateKit.format(endTime1, "yyyy-MM-dd HH:mm:ss");
								//符合时间段范围才生成
								if (currentTime.getTime() >= beginTime1.getTime()
										&& currentTime.getTime() <endTime1.getTime()) {
									// 先查询IQC检验是否有生成过 如果生成过 不在生成新的
									String qmIpqcDocSql = "";
									if (dbType.equals("pg")) {
										qmIpqcDocSql = "SELECT COUNT(*) FROM T_QM_IPQC_DOC T\r\n"
												+ " WHERE T.AREA_SN = ? AND T.MODEL_CODE_ID = ? AND T.DATA_AUTH=? AND T.STATUS='1' \r\n"
												+ "   AND T.CREATE_TIME >= TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS')\r\n"
												+ "   AND T.CREATE_TIME < TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS')";
									} else {
										qmIpqcDocSql = "SELECT COUNT(*) FROM T_QM_IPQC_DOC T\r\n"
												+ " WHERE T.AREA_SN = ? AND T.MODEL_CODE_ID = ? AND T.DATA_AUTH=? AND T.STATUS='1'\r\n"
												+ "   AND T.CREATE_TIME >= TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS')\r\n"
												+ "   AND T.CREATE_TIME < TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS')";
									}
									int ipqcDocCount = ServiceFacade.getDaoSupport().queryForInt(qmIpqcDocSql, ararSn,
											modelCodeId, dataAuth, beginTimeStr, endTimeStr);
									if (ipqcDocCount == 0) {
										String ipqcId = IdKit.getSortedID();
										// 根据方案ID 查找到对应方案项目
										IWrapper<QmIpqcSchemeItem> schemeItemWrapper = WrapperBuilder
												.create(QmIpqcSchemeItem.class);
										schemeItemWrapper.eq(QmIpqcSchemeItem::getSchemeId, schemeId);
										List<QmIpqcSchemeItem> qmIpqcSchemeItems = ServiceFacade.getDaoSupport()
												.queryForBeanList(schemeItemWrapper);
										if (qmIpqcSchemeItems.size() > 0) {
											for (int k = 0; k < qmIpqcSchemeItems.size(); k++) {
												QmIpqcSchemeItem qmIpqcSchemeItem = qmIpqcSchemeItems.get(k);
												// 创建IPQC巡检单据检验项目
												QmIpqcDocItem qmIpqcDocItem = new QmIpqcDocItem();
												qmIpqcDocItem.setId(IdKit.getSortedID());
												qmIpqcDocItem.setDeptId(deptId);
												qmIpqcDocItem.setDataAuth(dataAuth);
												qmIpqcDocItem.setCreateUser(createUser);
												qmIpqcDocItem.setCreateTime(currentTime);
												qmIpqcDocItem.setDocNo(docNo);
												qmIpqcDocItem.setIpqcDocId(ipqcId);
												qmIpqcDocItem.setTestItemId(qmIpqcSchemeItem.getItemId());
												ServiceFacade.getDaoSupport().insert(qmIpqcDocItem);
											}

										}
										QmIpqcDoc qmIpqcDoc = new QmIpqcDoc();
										qmIpqcDoc.setId(ipqcId);
										qmIpqcDoc.setDataAuth(dataAuth);
										qmIpqcDoc.setDeptId(deptId);
										qmIpqcDoc.setCreateTime(currentTime);
										qmIpqcDoc.setCreateUser(createUser);
										qmIpqcDoc.setDocNo(docNo);
										qmIpqcDoc.setModelCodeId(modelCodeId);
										qmIpqcDoc.setAreaSn(ararSn);
										// 1 是开立
										qmIpqcDoc.setStatus("1");
										// 5 是触发器生成
										qmIpqcDoc.setDocSource("5");
										qmIpqcDoc.setSchemeId(schemeId);
										ServiceFacade.getDaoSupport().insert(qmIpqcDoc);
									}
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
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
