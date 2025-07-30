package com.more.mes.common.barcode;

import java.io.IOException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.Lock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.barcodeconfigura.BarcodeVal;
import com.more.buss.db.baseinfo.code.config.CoMidSplitSn;
import com.more.fw.api.cache.CachingService;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.lock.LockHolder;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.BooleanKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.constants.MCConstants;

import moredev.systemmodel.datacollection.dao.CollectionDao;

/**
 * @Description:条码解析工具类
 * @version 1.0
 * @author hqj
 * @date 2022年9月21日 上午9:05:06 2022-12-1 wzy 添加最大流水号长度校验
 */
public class GetSnService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetSnService.class);
//	private ModelService modelService = (ModelService) SpringContextUtil.getBean("modelService");

	private String USERID;

	private int MAXNUM = 0;

	/**
	 * 
	 * 解析参数转为MAP对象
	 *
	 * @param param 传递的参数
	 * @return
	 */
	private Map<String, String> getParamMap(String param) {
		Map<String, String> result = new HashMap<String, String>();
		if (StrKit.isNotBlank(param)) {
			String[] paramList = param.split(";");
			for (int i = 0; i < paramList.length; i++) {
				String tempValue = paramList[i];
				String[] keyValue = tempValue.split(":");
				result.put(keyValue[0], keyValue[1].replaceAll("\'", ""));// 去掉参数前后的'
			}
		}
		return result;
	}

	/**
	 * 
	 * 数据项配置的传入参数、或sql语句或存储过程，执行对应的内容并返回
	 *
	 * 有问题，待处理
	 * 
	 * @param configureType 传入类型
	 * @param sourceStr     传入内容（空，sql，存储过程）
	 * @param params        解析完成的参数
	 * @return 解析处理后的结果
	 */
	// 获取数据项
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private String getCodeSegment(String configureType, String sourceStr, Map<String, String> params) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
		try {
			sourceStr = sourceStr.toUpperCase(); // 转为大小
			sourceStr = sourceStr.replaceAll(";", "");
			String regex = "(?<=\\{)(.+?)(?=\\})";
			if ("1".equals(configureType)) {
				if (params.containsKey("M_PARAM")) {
					returnStr = params.get("M_PARAM");
				}
			} else if ("2".equals(configureType)) {
				// SQL NG6 NG7
				// 查找{}内的参数
				Pattern pattern = Pattern.compile(regex);
				Matcher matcher = pattern.matcher(sourceStr);
				List<String> listParam = new LinkedList();
				while (matcher.find()) {
					String key = matcher.group();
					if (params.containsKey(key)) {
						listParam.add(params.get(key));
					} else {
						// 直接报错，提示参数键值对不上
						return returnStr = "NG12";
						// break;
					}
				}
				int size = listParam.size();
				Object[] objs = new Object[size];
				for (int i = 0; i < size; i++) {
					objs[i] = listParam.get(i);
				}
				String replaceRegex = "\\{[^{}]+\\}";
				String replacement = "?";

				sourceStr = sourceStr.replaceAll(replaceRegex, replacement);// 正则表达式{}内的内容替换为?。
				itemList = daoSupport.queryForMapList(sourceStr, objs);

				if (itemList.size() > 1) {
					returnStr = "NG6";
				} else if (itemList.size() == 0) {
					returnStr = "NG7";
				} else {
					Map<String, Object> tempMap = itemList.get(0);
					Iterator<Entry<String, Object>> i = ((Map<String, Object>) tempMap).entrySet().iterator();
					Entry entry = i.next();
					returnStr = StrKit.toString(entry.getValue());
				}
			} else if ("3".equals(configureType)) {
				String patcherStr = "";
				// 查找()内的内容
				Pattern pattern = Pattern.compile(regex);
				Matcher matcher = pattern.matcher(sourceStr);
				while (matcher.find()) {
					patcherStr = matcher.group();
				}
				List<Object> list = new ArrayList<Object>();
				String[] arr = patcherStr.split(",");
				for (int i = 0; i < arr.length; i++) {
					if (params.containsKey(arr[i])) {
						list.add(params.get(arr[i]));
					} else {
						// 直接报错，提示参数键值对不上
						return returnStr = "NG13";
					}
				}
				// 替换()的内容为空
				sourceStr = sourceStr.replaceAll("\\([^{}]+\\)", "");
				int[] outMap = new int[] { Types.VARCHAR };
				Object[] relist = daoSupport.executeProcedure(sourceStr, list.toArray(), outMap);
				// 结果
				String res = (String) relist[0];
				if (relist.length == 0) {
					returnStr = "NG9";
				} else if (relist.length > 1) {
					returnStr = "NG10";
				} else if ("failure".equals(res)) {
					returnStr = "NG8";
				} else {
					returnStr = res;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.toString());
			returnStr = "NG1";
		}
		return returnStr;
	}

	// 获取日期变量
	@SuppressWarnings("unchecked")
	private String getDateStr(String bvId) {
		CachingService cachingService = ServiceFacade.getAppShareCachingService();
		Map<String, String> dateTypeMap = cachingService.getValue(MCConstants.PRO_SN_SERVICE_CACHE,
				MCConstants.SN_DATE_STR1, Map.class);
		String dateValMapStr = cachingService.getValue(MCConstants.PRO_SN_SERVICE_CACHE, MCConstants.SN_DATE_STR2,
				String.class);
		Map<String, List<BarcodeVal>> dateValMap = null;
		if (dateTypeMap == null) {
			dateTypeMap = MapKit.newHashMap();
		}
		if (StrKit.isBlank(dateValMapStr)) {
			dateValMap = MapKit.newHashMap();
		} else {
			try {
				dateValMap = (Map<String, List<BarcodeVal>>) CollectionDao.serializeToObject(dateValMapStr);
			} catch (ClassNotFoundException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		// T_CO_BARCODE_VAL
		// T_CO_BARCODE_VARIABLES
		// type：年 2,月 3,日 4
		String returnStr = "";
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			Calendar now = Calendar.getInstance();
			String year = now.get(Calendar.YEAR) + "";
			String month = (now.get(Calendar.MONTH) + 1) + "";
			String day = now.get(Calendar.DAY_OF_MONTH) + "";
			String type = "";
			if (dateTypeMap.containsKey(bvId)) {
				type = dateTypeMap.get(bvId);
			} else {
				String sql = "SELECT T.DECIMAL_DIGITS,T.BARCODE_TYPE FROM T_CO_BARCODE_VARIABLES T WHERE T.ID=?";
				List<Map<String, Object>> list = daoSupport
						.convertMapKey(daoSupport.queryForMapList(sql, new Object[] { bvId }), MapKeyCaseType.UPPER);
				type = StrKit.toString(list.get(0).get("BARCODE_TYPE"));
				dateTypeMap.put(bvId, type);
				cachingService.put(MCConstants.PRO_SN_SERVICE_CACHE, MCConstants.SN_DATE_STR1, dateTypeMap);
			}
			// String sql = "SELECT T.DISPLAY_VAL FROM T_CO_BARCODE_VAL T WHERE T.BV_ID=?
			// AND T.ORIGINAL_VALUE=?";
			String sql = "SELECT * FROM T_CO_BARCODE_VAL T WHERE T.BV_ID=? ";
			List<BarcodeVal> barcodeValList = new ArrayList<>();
			if (dateValMap.containsKey(bvId)) {
				barcodeValList = dateValMap.get(bvId);
			} else {
				barcodeValList = daoSupport.queryForBeanList(sql, new Object[] { bvId }, BarcodeVal.class);
				dateValMap.put(bvId, barcodeValList);
				cachingService.put(MCConstants.PRO_SN_SERVICE_CACHE, MCConstants.SN_DATE_STR2,
						CollectionDao.serialize(dateValMap));
			}
			List<Map<String, Object>> list = new ArrayList<>();
			if ("2".equals(type)) {
				// list = daoSupport.queryForMapList(sql, new Object[] { bvId, year });
				returnStr = barcodeValList.stream().filter(n -> year.equals(n.getOriginalValue()))
						.map(n -> n.getDisplayVal()).findFirst().get();
			} else if ("3".equals(type)) {
				// list = daoSupport.queryForMapList(sql, new Object[] { bvId, month });
				returnStr = barcodeValList.stream().filter(n -> month.equals(n.getOriginalValue()))
						.map(n -> n.getDisplayVal()).findFirst().get();
			} else if ("4".equals(type)) {
				// list = daoSupport.queryForMapList(sql, new Object[] { bvId, day });
				returnStr = barcodeValList.stream().filter(n -> day.equals(n.getOriginalValue()))
						.map(n -> n.getDisplayVal()).findFirst().get();
			}
			// returnStr = StrKit.toString(list.get(0).get("DISPLAY_VAL"));
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.toString());
			returnStr = "NG3";
		}
		return returnStr;
	}

	// 获取流水号
	@SuppressWarnings("unchecked")
	private String getSerialNum(String bvId, String startResetStr, String startSeq, String itemLen, String fillType,
			String fillChar, String dataAuth) {
		return getSerialNum(bvId, startResetStr, startSeq, itemLen, fillType, fillChar, dataAuth, itemLen);
	}

	@SuppressWarnings("unchecked")
	private String getSerialNum(String bvId, String startResetStr, String startSeq, String itemLen, String fillType,
			String fillChar, String dataAuth, String maxItemLen) {

		CachingService cachingService = ServiceFacade.getAppShareCachingService();
		Map<String, String> snDigMap = cachingService.getValue(MCConstants.PRO_SN_SERVICE_CACHE,
				MCConstants.SN_SERIAL_NUM1, Map.class);
		String snValMapStr = cachingService.getValue(MCConstants.PRO_SN_SERVICE_CACHE, MCConstants.SN_SERIAL_NUM2,
				String.class);
		Map<String, List<BarcodeVal>> snValMap = null;
		if (snDigMap == null) {
			snDigMap = MapKit.newHashMap();
		}
		if (StrKit.isBlank(snValMapStr)) {
			snValMap = MapKit.newHashMap();
		} else {
			try {
				snValMap = (Map<String, List<BarcodeVal>>) CollectionDao.serializeToObject(snValMapStr);
			} catch (ClassNotFoundException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		// T_CO_BARCODE_VAL
		// T_CO_BARCODE_VARIABLES
		String returnStr = "";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		try {
			if (!snDigMap.containsKey(bvId)) {
				String sql = "SELECT T.DECIMAL_DIGITS,T.BARCODE_TYPE FROM T_CO_BARCODE_VARIABLES T WHERE T.ID=?  ";
				List<Map<String, Object>> list2 = daoSupport.queryForMapList(sql, new Object[] { bvId });
				snDigMap.put(bvId, StrKit.toString(list2.get(0).get("DECIMAL_DIGITS")));
				cachingService.put(MCConstants.PRO_SN_SERVICE_CACHE, MCConstants.SN_SERIAL_NUM1, snDigMap);
			}

			int maxNum = MAXNUM;
			if (!snValMap.containsKey(bvId)) {
				// 流水号进制转换
				String sql = "SELECT T.DISPLAY_VAL FROM T_CO_BARCODE_VAL T WHERE T.BV_ID=?  ORDER BY SEQ";
				List<BarcodeVal> list = daoSupport.queryForBeanList(sql, new Object[] { bvId }, BarcodeVal.class);
				snValMap.put(bvId, list);
				cachingService.put(MCConstants.PRO_SN_SERVICE_CACHE, MCConstants.SN_SERIAL_NUM2,
						CollectionDao.serialize(snValMap));

			}
			Object[] chs = snValMap.get(bvId).stream().map(n -> n.getDisplayVal()).collect(Collectors.toList())
					.toArray();

			StringBuilder sb = new StringBuilder();
			int decimalDigits = Integer.parseInt(snDigMap.get(bvId));
			while (maxNum != 0) {
				sb.insert(0, chs[maxNum % decimalDigits]);
				maxNum = maxNum / decimalDigits;
			}
			returnStr = sb.toString();
			int strLen = returnStr.length();
			int tempLen = Integer.parseInt(itemLen);
			// 如果流水号长度<strLen , 使用最大流水号长度进行校验，最大流水号长度>strLen ,则继续按照条码配置生成数据 wzy 2022-12-1
			if (strLen > tempLen) {
				tempLen = Integer.parseInt(maxItemLen);
				if (strLen > tempLen) {
					returnStr = "NG5";
					return returnStr;
				}
			}

			if ("2".equals(fillType)) {
				// 左填充
				String tempStr = "%" + tempLen + "s";
				returnStr = String.format(tempStr, returnStr).replace(' ', fillChar.charAt(0));
			} else if ("3".equals(fillType)) {
				// 右填充
				String tempStr = "%-" + tempLen + "s";
				returnStr = String.format(tempStr, returnStr).replace(' ', fillChar.charAt(0));
			}

		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.toString());
			returnStr = "NG4";
		}
		return returnStr;
	}

	// 保存流水号递增
	@SuppressWarnings("unchecked")
	private void saveMaxNum(String startITEM_SN, String startNum, String dataAuth) {
		List<String> lockData = new ArrayList<String>();
		List<String> lockUser = new ArrayList<String>();
//		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport(); // 流水码使用单独事务提交
//		JdbcTransactionDefinition transactionDefinition = transactionSupport.getTransactionDefinition();
//		transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
//		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
//		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction(transactionDefinition);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//		StampedLock stampLock = LockKit.createStampLock();
//		long tryWriteLock = stampLock.tryWriteLock();
		try {
			lockData.add(startITEM_SN);
			lockUser.add(USERID);
			//if (lockData.isEmpty() || tryWriteLock != 0) {
				String sql = "SELECT T.ID,T.MAX_NUM FROM T_CO_MID_SPLIT_SN T WHERE T.ITEM_SN=? AND T.DATA_AUTH=? ";
				List<Map<String, Object>> list = daoSupport.queryForMapList(sql,
						new Object[] { startITEM_SN, dataAuth });
				if ((list == null) || list.isEmpty()) {
					// 不存在 新增
					CoMidSplitSn coMidSplitSn = new CoMidSplitSn();
					coMidSplitSn.setDataAuth(dataAuth);
					coMidSplitSn.setItemSn(startITEM_SN);
					coMidSplitSn.setMaxNum(startNum);
					coMidSplitSn.setUserId(USERID);
					daoSupport.insert(coMidSplitSn);
				} else {
					// 存在 获取最大流水 并修改最大流水号 废除,使用外部传入
					//int tempNo = Integer.parseInt(StrKit.toString(list.get(0).get("MAX_NUM")));
					//tempNo = tempNo + 1;
					CoMidSplitSn coMidSplitSn = daoSupport.find(list.get(0).get("ID").toString(), CoMidSplitSn.class);
					coMidSplitSn.setUserId(USERID);
					coMidSplitSn.setMaxNum(startNum);
					daoSupport.insertOrUpdate(coMidSplitSn);
				}
			//}
			//transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//transactionManager.rollback(transactionStatus);
			LOGGER.error(e.toString());
			e.printStackTrace();
		} finally {
			//stampLock.unlockWrite(tryWriteLock);
		}
	}

	/**
	 * 
	 * JAVA版生成 工单产品流水号 流水码需唯一，生成后，系统会用事务记录流水码的最大数
	 * 
	 * @param configureId
	 * @param params
	 * @param codeNum
	 * @param userId
	 * @param dataAuth
	 * @return res :ON/NG 返回一个map对象，包含两个参数res 和list，res为ok,list标识返回条码的集合，逗号隔开 list
	 *         :STRING,STRING errmsg :""错误的信息。当res为NG时，msg为错误提示信息
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Object> getSnByConfigureId(String configureId, String params, String codeNum, String userId,
			String dataAuth) {
		return getSnByConfigureId(configureId, params, codeNum, userId, dataAuth, "");
	}

	public Map<String, Object> getSnByConfigureId(String configureId, String params, String codeNum, String userId,
			String dataAuth, String prefix) {
		ServiceFacade.getAppShareCachingService().clear(MCConstants.PRO_SN_SERVICE_CACHE);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> result = new HashMap<String, Object>();// 返回结果
		USERID = userId;
		// T_CO_SN_CONFIGURE
		// T_CO_SN_CONFIGURE_DETAIL
		// T_CO_MID_SPLIT_SN
		String errmsg = "";// 错误信息
		boolean flag = true; // 处理结果标志 成功true 失败false
		String flagStr = "";// 错误转义
		List<String> returnList = new ArrayList<String>(); // 流水号的集合
		String startNum = "";
		int codeNumber = 1;
		if (codeNum != null && !"".equals(codeNum)) {
			codeNumber = Integer.parseInt(codeNum);
		}
		String sql = "SELECT T.CODE_SEGMENT   CODE_SEGENT,  T.ITEM_VALUE     ITEM_VALUE, "
				+ " T.ITEM_LEN       ITEM_LEN,  T.FILL_TYPE      FILL_TYPE, "
				+ " T.FILL_CHAR      FILL_CHAR,  T.START_NUM      START_SEQ, "
				+ " T.START_RESET    START_RESET,  T.CONFIGURE_TYPE CONFIGURE_TYPE, T.MAX_ITEM_LEN MAX_ITEM_LEN, "
				+ " T.CONFIGURE_VAL  CONFIGURE_VAL  FROM T_CO_SN_CONFIGURE_DETAIL T "
				+ " WHERE T.CONFIGURE_ID = ? AND T.DATA_AUTH=?  ORDER BY T.CONFIGURE_SEQ ";
		List<Map<String, Object>> snList = daoSupport.queryForMapList(sql, new Object[] { configureId, dataAuth });
		if (snList.isEmpty() || snList == null) {
			errmsg = "条码配置明细信息为空";
			flag = false;
		} else {
			Map<String, String> paramMap = this.getParamMap(params);
			int len = snList.size();
			// 获取流水SN的前缀
			String startResetStr = "";
			for (int i = 0; i < len; i++) {
				// 是否配置 “流水号计算” 标志
				String startReset = StrKit.toString(snList.get(i).get("START_RESET"));
				if ("Y".equals(startReset)) {
					String codeSegment = StrKit.toString(snList.get(i).get("CODE_SEGENT"));
					// 数据项
					if ("1".equals(codeSegment)) {
						String configureType = StrKit.toString(snList.get(i).get("CONFIGURE_TYPE"));
						String configureVal = StrKit.toString(snList.get(i).get("CONFIGURE_VAL"));
						// configureType 1 传入参数 2 SQL 3 存储过程
						String tempStr = "";
						try {
							tempStr = getCodeSegment(configureType, configureVal, paramMap);
							flagStr = tempStr;
							startResetStr += tempStr;
						} catch (Exception e) {
							flag = false;
							errmsg = "数据项解析错误";
							e.printStackTrace();
							break;
						}
					}
					// 文本
					else if ("2".equals(codeSegment)) {
						String itemValue = StrKit.toString(snList.get(i).get("ITEM_VALUE"));
						startResetStr += itemValue;
						flagStr = itemValue;
					}
					// 日期变量
					else if ("3".equals(codeSegment)) {
						String tempStr = "";
						String bvId = StrKit.toString(snList.get(i).get("ITEM_VALUE"));
						tempStr = getDateStr(bvId);
						startResetStr += tempStr;
						flagStr = tempStr;
					}
				}
				if ("NG1".equals(flagStr)) {
					flag = false;
					errmsg = "未知错误(数据项)";
					break;
				} else if ("NG3".equals(flagStr)) {
					flag = false;
					errmsg = "未知错误(日期变量)";
					break;
				} else if ("NG6".equals(flagStr)) {
					flag = false;
					errmsg = "数据源返回多笔数据";
					break;
				} else if ("NG7".equals(flagStr)) {
					flag = false;
					errmsg = "数据源查询无数据";
					break;
				} else if ("NG8".equals(flagStr)) {
					flag = false;
					errmsg = "存储过程返回值错误";
					break;
				} else if ("NG9".equals(flagStr)) {
					flag = false;
					errmsg = "存储过程无返回值";
					break;
				} else if ("NG10".equals(flagStr)) {
					flag = false;
					errmsg = "存储过程输出多个值";
					break;
				} else if ("NG11".equals(flagStr)) {
					flag = false;
					errmsg = "数据源存储过程不允许输入参数";
					break;
				} else if ("NG12".equals(flagStr)) {
					flag = false;
					errmsg = "SQL解析参数没有找到";
					break;
				} else if ("NG13".equals(flagStr)) {
					flag = false;
					errmsg = "存储过程解析参数没有找到";
					break;
				}
			}
			if (flag == true) {
				// 如果前缀为空 更新为' '
				if (StrKit.isBlank(startResetStr)) {
					startResetStr = " ";
				}
				// 获取分布式锁
				LockHolder lockHolder = ServiceFacade.getLockHolder();
				// 根据key获取可重入锁，默认为服务作用域
				Lock lock = lockHolder.getLock("getSnByConfigureId_startResetStr_" + startResetStr);
				lock.lock();
				try {
					String tempSql = "SELECT T.MAX_NUM FROM T_CO_MID_SPLIT_SN T WHERE T.ITEM_SN=? and T.DATA_AUTH=? ";
					List<Map<String, Object>> list = daoSupport.queryForMapList(tempSql,
							new Object[] { startResetStr, dataAuth });
					if (list == null || list.isEmpty()) {
						String sql1 = "SELECT T.CODE_SEGMENT   CODE_SEGENT,  T.ITEM_VALUE     ITEM_VALUE, "
								+ " T.ITEM_LEN       ITEM_LEN,  T.FILL_TYPE      FILL_TYPE, "
								+ " T.FILL_CHAR      FILL_CHAR,  T.START_NUM      START_SEQ, "
								+ " T.START_RESET    START_RESET,  T.CONFIGURE_TYPE CONFIGURE_TYPE, "
								+ " T.CONFIGURE_VAL  CONFIGURE_VAL  FROM T_CO_SN_CONFIGURE_DETAIL T "
								+ " WHERE T.CONFIGURE_ID = ? AND T.DATA_AUTH=? AND T.CODE_SEGMENT = '4' "
								+ " ORDER BY T.CONFIGURE_SEQ ";
						List<Map<String, Object>> snList1 = daoSupport.queryForMapList(sql1,
								new Object[] { configureId, dataAuth });

						String tempStartSeq = StrKit.toString(snList.get(0).get("START_SEQ"));
						if (tempStartSeq == null || "".equals(tempStartSeq)) {
							MAXNUM = 1;
						} else {
							MAXNUM = Integer.parseInt(tempStartSeq);
						}
					} else {
						MAXNUM = Integer.parseInt(StrKit.toString(list.get(0).get("MAX_NUM")));
					}
					String startSeq = null;
					String itemLen = null;
					String fillType = null;
					String fillChar = null;
					String itemValue = null;
					String maxItemLen = null;
					String tempSnStr2 = "";
					for (int i = 0; i < len; i++) {
						String tempSnStr = "";
						String codeSegment = StrKit.toString(snList.get(i).get("CODE_SEGENT"));
						if ("1".equals(codeSegment)) {
							// 数据项
							String configureType = StrKit.toString(snList.get(i).get("CONFIGURE_TYPE"));
							String configureVal = StrKit.toString(snList.get(i).get("CONFIGURE_VAL"));
							tempSnStr = getCodeSegment(configureType, configureVal, paramMap);
						} else if ("2".equals(codeSegment)) {
							// 文本
							String itemValues = StrKit.toString(snList.get(i).get("ITEM_VALUE"));
							tempSnStr = itemValues;
						} else if ("3".equals(codeSegment)) {
							// 日期变量
							String bvId = StrKit.toString(snList.get(i).get("ITEM_VALUE"));
							tempSnStr = getDateStr(bvId);
						} else if ("4".equals(codeSegment)) {
							// 流水号
							startNum = StrKit.toString(snList.get(i).get("START_SEQ"));
							startSeq = StrKit.toString(snList.get(i).get("START_SEQ"));
							itemLen = StrKit.toString(snList.get(i).get("ITEM_LEN"));
							fillType = StrKit.toString(snList.get(i).get("FILL_TYPE"));
							fillChar = StrKit.toString(snList.get(i).get("FILL_CHAR"));
							itemValue = StrKit.toString(snList.get(i).get("ITEM_VALUE"));
							maxItemLen = StrKit.toString(snList.get(i).get("MAX_ITEM_LEN"));
							tempSnStr = "%$";
						}
						if ("NG1".equals(flagStr)) {
							flag = false;
							errmsg = "未知错误(数据项)";
							break;
						} else if ("NG3".equals(flagStr)) {
							flag = false;
							errmsg = "未知错误(日期变量)";
							break;
						} else if ("NG6".equals(flagStr)) {
							flag = false;
							errmsg = "数据源返回多笔数据";
							break;
						} else if ("NG7".equals(flagStr)) {
							flag = false;
							errmsg = "数据源查询无数据";
							break;
						} else if ("NG8".equals(flagStr)) {
							flag = false;
							errmsg = "存储过程返回值错误";
							break;
						} else if ("NG9".equals(flagStr)) {
							flag = false;
							errmsg = "存储过程无返回值";
							break;
						} else if ("NG10".equals(flagStr)) {
							flag = false;
							errmsg = "存储过程输出多个值";
							break;
						}
						if ("NG4".equals(tempSnStr)) {
							flag = false;
							errmsg = "未知错误(流水号)";
							break;
						} else if ("NG5".equals(tempSnStr)) {
							flag = false;
							errmsg = "流水号超出设置的位数";
							break;
						} else if ("NG11".equals(flagStr)) {
							flag = false;
							errmsg = "数据源存储过程不允许输入参数";
							break;
						} else if ("NG12".equals(flagStr)) {
							flag = false;
							errmsg = "SQL解析参数没有找到";
							break;
						} else if ("NG13".equals(flagStr)) {
							flag = false;
							errmsg = "存储过程解析参数没有找到";
							break;
						}
						tempSnStr2 += tempSnStr;
					}
					String tempSnStr;
					String returnSn;
					for (int j = 0; j < codeNumber; j++) {
						tempSnStr = getSerialNum(itemValue, startResetStr, startSeq, itemLen, fillType, fillChar,
								dataAuth, maxItemLen);
						returnSn = prefix + tempSnStr2.replace("%$", tempSnStr);
						MAXNUM++;
						if (flag == false) {
							returnList.add(errmsg);
							break;
						} else {
							returnList.add(returnSn);
						}
					}

					// 20240918 放到循环外一次更新
					saveMaxNum(startResetStr, String.valueOf(MAXNUM), dataAuth);
				} finally {
					lock.unlock();
				}
			}
		}
		result.put("res", flag);
		result.put("list", returnList);
		result.put("errmsg", errmsg);
		return result;
	}

	public String getSnForWordOrder(String dataAuth, String productConfigure, String productSnPrefix,
			String PRODUCT_COUNT, String userId) {
		String returnStr = "";
		// String configureId = "";
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		if ("".equals(productConfigure) || productConfigure == null || "null".equals(productConfigure)
				|| "undefined".equals(productConfigure)) {
			productConfigure = "";
		}
		if ("".equals(productSnPrefix) || productSnPrefix == null || "null".equals(productSnPrefix)
				|| "undefined".equals(productSnPrefix)) {
			productSnPrefix = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_PARAM:'" + productSnPrefix;
		// returnStr = getSnByProcedure(dataAuth, productConfigure, params,
		// PRODUCT_COUNT, userId);
		Map<String, Object> map = getSnByConfigureId(productConfigure, params, PRODUCT_COUNT, userId, dataAuth);
		if (map != null && !map.isEmpty()) {
			List tempList = (List) map.get("list");
			returnStr = String.join(",", tempList);
		}
		return returnStr;
	}

	/**
	 * 
	 * 调用生成条码的存储过程
	 *
	 * @param dataAuth    组织机构
	 * @param configureId 条码生成配置ID
	 * @param params      参数
	 * @param codeNum     数量
	 * @return 条码信息（多条逗号隔开）
	 */
	@SuppressWarnings("unchecked")
	public String getSnByProcedure(String dataAuth, String configureId, String params, String codeNum, String userId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String procedureName = "P_C_GET_SN";
		List<Object> list = new ArrayList<Object>();
		list.add(dataAuth);
		list.add(configureId);// 条码生成配置ID
		list.add(params); // sql的参数
		list.add(codeNum); // 条码的数量
		list.add(userId);
		list.add(HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale());
		int[] outMap = new int[] { Types.VARCHAR, Types.VARCHAR };
		Object[] relist = daoSupport.executeProcedure(procedureName, list.toArray(), outMap);
		String res = (String) relist[1]; // 结果
		String returnStr = "";
		if (!"OK".equals(res)) {
			returnStr = res;
		} else {
			returnStr = (String) relist[0];
		}
		return returnStr;
	}

	/**
	 * 
	 * 生产仓库单据流水号
	 * 
	 * @param docType      单据类型（DJ11,DJ10）
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @return 单据流水号信息
	 * @throws ParseException 2021-07-07 xk 添加异常NG判断
	 */
	@SuppressWarnings({ "unchecked" })
	public String getSnForDocNum(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 查找收发类型对应的条码规则
		tempSql = "SELECT T.DOC_SN_RULE CREATE_RULE FROM T_WMS_DOC_DISPATCH_TYPE T WHERE T.DOC_TYPE_SN=? AND T.DISPATCH_SN=? AND T.DATA_AUTH=? AND T.DOC_SN_RULE IS NOT NULL ";
		list = daoSupport.queryForMapList(tempSql, new Object[] { docType, dispatchType, dataAuth });
		if (list.isEmpty() || list == null || StrKit.isEmptyIfStr(list.get(0).get("CREATE_RULE"))) {
			tempSql = "SELECT T.DOC_SN_RULE CREATE_RULE FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=? ";
			// 查找单据类型的条码规则
			list = daoSupport.queryForMapList(tempSql, new Object[] { docType, dataAuth });
			// lzq修改 此处的判断忽略了默认生成规则的配置，故弃用
			/*
			 * if (list.isEmpty() || list == null) { returnStr = "NG:单据类型配置未配置"; return
			 * returnStr; }
			 */
			tempSql = "SELECT T.DOC_SN_RULE CREATE_RULE FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=? AND T.DOC_SN_RULE IS NOT NULL";
			list = daoSupport.queryForMapList(tempSql, new Object[] { docType, dataAuth });
			if (list.isEmpty() || list == null || StrKit.isEmptyIfStr(list.get(0).get("CREATE_RULE"))) {
				// 查找默认的条码规则
				tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='1' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
				list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
				if (list.isEmpty() || list == null) {
					tempFlag = false;
				}
			}
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置，且未配置默认生成规则";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			// 2021-07-07 xk 添加异常NG判断
			if ("false".equals(String.valueOf(map.get("res")))) {
				returnStr = "NG:" + String.valueOf(map.get("errmsg"));
				return returnStr;
			}
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 获取工装夹具的条码信息
	 *
	 * @param itemCode 工装料号
	 * @param jigType  工装类型
	 * @param emp      员工号
	 * @param dataAuth 组织机构
	 * @param num      数量
	 * @return 工装夹具的条码信息
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public synchronized String getSnForJigCode(String ruleId, String itemCode, String jigType, String emp,
			String dataAuth, int num) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(itemCode) || itemCode == null || "null".equals(itemCode) || "undefined".equals(itemCode)) {
			itemCode = "";
		}
		if ("".equals(jigType) || jigType == null || "null".equals(jigType) || "undefined".equals(jigType)) {
			jigType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_ITEM_CODE:'" + itemCode + "';M_JIG_TYPE:'" + jigType + "';M_EMP:'" + emp + "';M_DATA_AUTH:'"
				+ dataAuth + "'";
		String codeNum = num + "";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 获取工装配置的条码信息
		if ("".equals(ruleId)) {
			// 获取“工装料号”默认的条码规则
			tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='JIG_SN_TYPE' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
			list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
			if (list.isEmpty() || list == null) {
				tempFlag = false;
			} else {
				configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			}
		} else {
			configureId = ruleId;
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 获取辅料制具的条码信息
	 *
	 * @param itemCode 辅料制具料号
	 * @param itemType 辅料制具类型
	 * @param emp      员工号
	 * @param dataAuth 组织机构
	 * @param num      数量
	 * @return 辅料制具的条码信息
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public synchronized String getSnForTinCode(String ruleId, String itemCode, String itemType, String emp,
			String dataAuth, int num) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(itemCode) || itemCode == null || "null".equals(itemCode) || "undefined".equals(itemCode)) {
			itemCode = "";
		}
		if ("".equals(itemType) || itemType == null || "null".equals(itemType) || "undefined".equals(itemType)) {
			itemType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_ITEM_CODE:'" + itemCode + "';M_ITEM_TYPE:'" + itemType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = num + "";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 获取辅料制具配置的条码信息
		if ("".equals(ruleId)) {
			// 获取“辅料制具料号”默认的条码规则
			tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='2' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
			list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
			if (list.isEmpty() || list == null) {
				tempFlag = false;
			} else {
				configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			}
		} else {
			configureId = ruleId;
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				if (BooleanKit.toBoolean(map.get("res").toString())) {
					List tempList = (List) map.get("list");
					returnStr = String.join(",", tempList);
				} else {
					returnStr = "NG:" + StrKit.toString(map.get("errmsg"));
				}

			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 获取设备编号的条码信息
	 *
	 * @param docType
	 * @param dispatchType
	 * @param emp
	 * @param dataAuth
	 * @return
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public String getSndevice(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='6' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null) {
			tempFlag = false;
		}
		if (tempFlag == false) {
			returnStr = "NG:设备编码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 获取来料打印的条码信息
	 *
	 * @param itemId   模板ID
	 * @param emp
	 * @param dataAuth
	 * @param num
	 * @return
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public String getSnForPrintItem(String itemId, String emp, String dataAuth, int num) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(itemId) || itemId == null || "null".equals(itemId) || "undefined".equals(itemId)) {
			itemId = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_ID:'" + itemId + "';M_EMP:'" + emp + "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = num + "";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='7' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL  AND T.DATA_AUTH=?";
		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null) {
			tempFlag = false;
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			// returnStr = getSnByProcedure(dataAuth, configureId, params, codeNum, emp);
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 生成IPQC巡检单据号
	 * 
	 * @param docType      单据类型（DJ11,DJ10）
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @return 单据流水号信息
	 * @throws ParseException
	 */
	@SuppressWarnings({ "unchecked" })
	public String getIPQCDocNum(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 查找收发类型对应的条码规则
		tempSql = "SELECT T.DOC_SN_RULE CREATE_RULE FROM T_WMS_DOC_DISPATCH_TYPE T WHERE T.DOC_TYPE_SN=? AND T.DISPATCH_SN=? AND T.DATA_AUTH=? AND T.DOC_SN_RULE IS NOT NULL ";
		list = daoSupport.queryForMapList(tempSql, new Object[] { docType, dispatchType, dataAuth });
		if (list.isEmpty() || list == null || StrKit.isEmptyIfStr(list.get(0).get("CREATE_RULE"))) {
			tempSql = "SELECT T.DOC_SN_RULE CREATE_RULE FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=? ";
			// 查找单据类型的条码规则
			list = daoSupport.queryForMapList(tempSql, new Object[] { docType, dataAuth });
			if (list.isEmpty() || list == null) {
				returnStr = "NG:单据类型配置未配置";
				return returnStr;
			}
			tempSql = "SELECT T.DOC_SN_RULE CREATE_RULE FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=? AND T.DOC_SN_RULE IS NOT NULL";
			list = daoSupport.queryForMapList(tempSql, new Object[] { docType, dataAuth });
			if (list.isEmpty() || list == null || StrKit.isEmptyIfStr(list.get(0).get("CREATE_RULE"))) {
				// 查找默认的条码规则
				tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='10' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
				list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
				if (list.isEmpty() || list == null) {
					tempFlag = false;
				}
			}
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				if (String.valueOf(map.get("res")).equals("false")) {
					returnStr = "NG:" + String.valueOf(map.get("errmsg"));
				} else {
					List tempList = (List) map.get("list");
					returnStr = String.join(",", tempList);
				}

			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 生成MRB单据号
	 * 
	 * @param docType      单据类型（DJ23）
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @return 单据流水号信息 changelog zqh 2020 9-29 传入参数M_PARAM
	 * @throws ParseException
	 */
	@SuppressWarnings({ "unchecked" })
	public String getMRBDocNum(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'" + ";M_PARAM:'MRB'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 查找收发类型对应的条码规则
		tempSql = "SELECT T.MRB_DOC_RULE CREATE_RULE FROM T_QM_SAMPLE_CONFIG T WHERE TEST_STEP = '1' AND DATA_AUTH = ? ";

		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null || StrKit.isEmptyIfStr(list.get(0).get("CREATE_RULE"))) {

			// 查找默认的条码规则
			tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='8' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
			list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
			if (list.isEmpty() || list == null) {
				tempFlag = false;
			}

		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 生成ECN编号
	 * 
	 * @param docType      单据类型（DJ23）
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @throws ParseException
	 */
	@SuppressWarnings({ "unchecked" })
	public String getECNDocNum(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'" + ";M_PARAM:'CHA'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 查找收发类型对应的条码规则
		/*
		 * tempSql =
		 * "SELECT T.MRB_DOC_RULE CREATE_RULE FROM T_QM_SAMPLE_CONFIG T WHERE TEST_STEP = '1' AND DATA_AUTH = ? "
		 * ;
		 * 
		 * list = modelService.listDataSql(tempSql, new Object[] { dataAuth }); if
		 * (list.isEmpty() || list == null ||
		 * StringUtils.isEmpty(list.get(0).get("CREATE_RULE"))) {
		 */

		// 查找默认的条码规则
		tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='13' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null) {
			tempFlag = false;
		}

		// }
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 生成生产指示单
	 * 
	 * @param docType      单据类型
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @return 单据流水号信息
	 * @throws ParseException
	 */
	@SuppressWarnings({ "unchecked" })
	public String getSnForPrepareDoc(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='14' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null) {
			tempFlag = false;
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 获取feeder 批量生成条码
	 *
	 * @param itemCode null
	 * @param itemType feeder类型
	 * @param emp      员工号
	 * @param dataAuth 组织机构
	 * @param num      数量
	 * @return feeder 的条码信息
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public synchronized String getSnForFeederSNs(String ruleId, String itemCode, String itemType, String emp,
			String dataAuth, int num) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(itemCode) || itemCode == null || "null".equals(itemCode) || "undefined".equals(itemCode)) {
			itemCode = "";
		}
		if ("".equals(itemType) || itemType == null || "null".equals(itemType) || "undefined".equals(itemType)) {
			itemType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_ITEM_CODE:'" + itemCode + "';M_ITEM_TYPE:'" + itemType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'";
		String codeNum = num + "";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 获取FEEDER配置的条码信息
		if ("".equals(ruleId)) {
			// 获取“FEEDER”默认的条码规则
			tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='16' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
			list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
			if (list.isEmpty() || list == null) {
				tempFlag = false;
			} else {
				configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			}
		} else {
			configureId = ruleId;
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 生成NCR编号
	 * 
	 * @param docType      单据类型（DJ23）
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @throws ParseException
	 */
	@SuppressWarnings({ "unchecked" })
	public String getNCRDocNum(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'" + ";M_PARAM:'ERR'";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 查找收发类型对应的条码规则
		/*
		 * tempSql =
		 * "SELECT T.MRB_DOC_RULE CREATE_RULE FROM T_QM_SAMPLE_CONFIG T WHERE TEST_STEP = '1' AND DATA_AUTH = ? "
		 * ;
		 * 
		 * list = modelService.listDataSql(tempSql, new Object[] { dataAuth }); if
		 * (list.isEmpty() || list == null ||
		 * StringUtils.isEmpty(list.get(0).get("CREATE_RULE"))) {
		 */

		// 查找默认的条码规则
		tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='9' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null) {
			tempFlag = false;
		}

		// }
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 生成检验单编号
	 * 
	 * @param docType      单据类型（DJ23）
	 * @param dispatchType 单据收发类型
	 * @param emp          员工号
	 * @param dataAuth     组织机构
	 * @throws ParseException
	 */
	@SuppressWarnings({ "unchecked" })
	public String getInspectionDocNum(String docType, String dispatchType, String emp, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		if ("".equals(docType) || docType == null || "null".equals(docType) || "undefined".equals(docType)) {
			docType = "";
		}
		if ("".equals(dispatchType) || dispatchType == null || "null".equals(dispatchType)
				|| "undefined".equals(dispatchType)) {
			dispatchType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_DOC_TYPE:'" + docType + "';M_DISPATCH_TYPE:'" + dispatchType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + "'" + ";M_PARAM:''";
		String codeNum = "1";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 查找收发类型对应的条码规则
		/*
		 * tempSql =
		 * "SELECT T.MRB_DOC_RULE CREATE_RULE FROM T_QM_SAMPLE_CONFIG T WHERE TEST_STEP = '1' AND DATA_AUTH = ? "
		 * ;
		 * 
		 * list = modelService.listDataSql(tempSql, new Object[] { dataAuth }); if
		 * (list.isEmpty() || list == null ||
		 * StringUtils.isEmpty(list.get(0).get("CREATE_RULE"))) {
		 */

		// 查找默认的条码规则
		tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='4' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
		if (list.isEmpty() || list == null) {
			tempFlag = false;
		}

		// }
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				if ("false".equals(StrKit.toString(map.get("res")))) {
					returnStr = "NG" + StrKit.toString(map.get("errmsg"));
				} else {
					List tempList = (List) map.get("list");
					returnStr = String.join(",", tempList);
				}
			}
		}
		return returnStr;
	}

	/**
	 * 
	 * 获取批次虚拟条码 批量生成条码
	 *
	 * @param emp      员工号
	 * @param dataAuth 组织机构
	 * @param num      数量
	 * @return 虚拟条码信息
	 * @throws ParseException
	 */
	@SuppressWarnings("unchecked")
	public synchronized String getSnForBatchScVirtualSn(String ruleId, String param, String emp, String dataAuth,
			int num) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String returnStr = "";
		String configureId = "";
		String itemCode = "";
		String itemType = "";
		if ("".equals(itemCode) || itemCode == null || "null".equals(itemCode) || "undefined".equals(itemCode)) {
			itemCode = "";
		}
		if ("".equals(itemType) || itemType == null || "null".equals(itemType) || "undefined".equals(itemType)) {
			itemType = "";
		}
		if ("".equals(emp) || emp == null || "null".equals(emp) || "undefined".equals(emp)) {
			emp = "";
		}
		if ("".equals(dataAuth) || dataAuth == null || "null".equals(dataAuth) || "undefined".equals(dataAuth)) {
			dataAuth = "";
		}
		String params = "M_ITEM_CODE:'" + itemCode + "';M_ITEM_TYPE:'" + itemType + "';M_EMP:'" + emp
				+ "';M_DATA_AUTH:'" + dataAuth + ";'M_PARAM:'" + param + "'";
		String codeNum = num + "";
		boolean tempFlag = true;
		String tempSql = "";
		List<Map<String, Object>> list = null;
		// 获取虚拟条码配置的条码信息
		if ("".equals(ruleId)) {
			// 获取“虚拟条码”默认的条码规则
			tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='17' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
			list = daoSupport.queryForMapList(tempSql, new Object[] { dataAuth });
			if (list.isEmpty() || list == null) {
				tempFlag = false;
			} else {
				configureId = StrKit.toString(list.get(0).get("CREATE_RULE"));
			}
		} else {
			configureId = ruleId;
		}
		if (tempFlag == false) {
			returnStr = "NG:条码生成规则未配置";
		} else {
			Map<String, Object> map = getSnByConfigureId(configureId, params, codeNum, emp, dataAuth);
			if (map != null && !map.isEmpty()) {
				List tempList = (List) map.get("list");
				returnStr = String.join(",", tempList);
			}
		}
		return returnStr;
	}
}
