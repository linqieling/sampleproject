package moredev.productionctrl.accefixture.acceitemrecord.service;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.baseinfo.code.config.CoMidSplitSn;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

import moredev.common.cls.command.MultilingualUtil;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.SnConfigDetailModel;

public class BarcodeGenerator {
    private final Logger LOGGER = LoggerFactory.getLogger(BarcodeGenerator.class);
    private Integer maxLotNo = 0;
    private String userId = "";
    private String dataAuth = "";
    private String configureId = "";
    private List<Map<String, Object>> barcodeVarList;

    public BarcodeGenerator(String configureId, String dataAuth, String userId) {
        this.dataAuth = dataAuth;
        this.userId = userId;
        this.configureId = configureId;
    }

    /**
     * JAVA版生成 工单产品流水号 流水码需唯一，生成后，系统会用事务记录流水码的最大数
     *
     * @param params
     * @param codeNum
     * @return res :ON/NG 返回一个map对象，包含两个参数res 和list，res为ok,list标识返回条码的集合，逗号隔开 list
     * :STRING,STRING errmsg :""错误的信息。当res为NG时，msg为错误提示信息
     * @throws ParseException
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> genrateSn(String params, int codeQty) {
        synchronized (BarcodeGenerator.class) {
            Map<String, Object> result = new HashMap<String, Object>();// 返回结果
            boolean flag = true; // 处理结果标志 成功true 失败false
            String errmsg = "";
            List<String> returnList = new ArrayList<String>(); // 生成的数据集合
            List<SnConfigDetailModel> mConfigList = getConfigList();

            if (mConfigList == null || mConfigList.size() == 0) {
                errmsg = "条码配置明细信息为空";
                flag = false;
            } else {
                try {
                    Map paramMap = getParamMap(params);
                    String resetTempSN = "";
                    for (SnConfigDetailModel config : mConfigList) {

                        switch (config.getCodeSegment()) {
                            case "1":// 数据源
//							config.setRealValue(
//									getCodeSegment(config.getConfigureType(), config.getConfigureVal(), paramMap));
//							if ("Y".equals(config.getStartReset())) {
//								resetTempSN += config.getRealValue();
//							}							
                                String configureType = StrKit.toString(config.getConfigureType());
                                String configureVal = StrKit.toString(config.getConfigureVal());
                                String flagStr = "";
                                String startResetStr = "";
                                // configureType 1 传入参数 2 SQL 3 存储过程
                                String tempStr = "";
                                try {
                                    tempStr = getCodeSegment(configureType, configureVal, paramMap);
                                    flagStr = tempStr;
                                    startResetStr += tempStr;
                                    config.setRealValue(tempStr);
                                    if ("Y".equals(config.getStartReset())) {
                                        resetTempSN += config.getRealValue();
                                    }
                                } catch (Exception e) {
                                    flag = false;
                                    errmsg = "数据项解析错误";
                                    e.printStackTrace();
                                    break;
                                }
                                break;
                            case "2":// 固定文本
                                config.setRealValue(config.getItemValue());
                                if ("Y".equals(config.getStartReset())) {
                                    resetTempSN += config.getRealValue();
                                }
                                break;
                            case "3":// 日期变量
                                config.setRealValue(getDateStr(config.getItemValue()));
                                if ("Y".equals(config.getStartReset())) {
                                    resetTempSN += config.getRealValue();
                                }
                                break;
                            case "4":// 流水号
                                break;
                        }
                    }
                    List<SnConfigDetailModel> lotNumList = mConfigList.stream()
                            .filter(x -> x.getCodeSegment().equals("4")).collect(Collectors.toList());
                    boolean isLotNum = false;
                    if (lotNumList != null && lotNumList.size() > 0) {
                        maxLotNo = getMaxLotNum(resetTempSN, lotNumList.get(0).getStartNum());
                        isLotNum = true;
                    }

                    for (int i = 0; i < codeQty; i++) {
                        String tempGenSn = "";
                        for (SnConfigDetailModel config : mConfigList) {
                            if ("4".equals(config.getCodeSegment())) {
                                tempGenSn += getLotNo(config, ++maxLotNo);
                            } else {
                                tempGenSn += config.getRealValue();
                            }
                        }
                        returnList.add(tempGenSn);
                    }
                    if (isLotNum) {
                        updateMaxLotNum(resetTempSN);
                    }
                    flag = true;
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    errmsg = e.getMessage();
                    flag = false;
                }
            }
            result.put("res", flag);
            result.put("list", returnList);
            result.put("errmsg", errmsg);
            //判断returnList是否有重复的数据有的话。给提示
            long count = returnList.stream().distinct().count();
            if (count != returnList.size()) {
                result.put("res", false);
                result.put("errmsg", "批量生成的sn存在重复值");
            }
            return result;
        }
    }

    @SuppressWarnings("unused")
    private List<SnConfigDetailModel> getConfigList() {
        String sql = "SELECT T.CODE_SEGMENT,\r\n" +
                "       T.ITEM_VALUE,\r\n" +
                "       T.ITEM_LEN,\r\n" +
                "       T.FILL_TYPE,\r\n" +
                "       T.FILL_CHAR,\r\n" +
                "       T.START_NUM,\r\n" +
                "       T.START_RESET,\r\n" +
                "       T.CONFIGURE_TYPE,\r\n" +
                "       T.CONFIGURE_VAL,\r\n" +
                "       T.MAX_ITEM_LEN ,\r\n" +
                "       T.CONFIGURE_SEQ FROM T_CO_SN_CONFIGURE_DETAIL T "
                + " WHERE T.CONFIGURE_ID = ? AND T.DATA_AUTH=?  ORDER BY T.CONFIGURE_SEQ ";
        List<Map<String, Object>> configList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{configureId, dataAuth});
        

        List<SnConfigDetailModel> mConfigList = new ArrayList<SnConfigDetailModel>();
        if (configList != null && configList.size() > 0) {
            for (Map<String, Object> config : configList) {
                SnConfigDetailModel _config = new SnConfigDetailModel();
                _config.setCodeSegment(StrKit.toString(config.get("CODE_SEGMENT")));
                _config.setConfigureSeq(Integer.valueOf(StrKit.toString(config.get("CONFIGURE_SEQ"))));
                _config.setConfigureType(StrKit.toString(config.get("CONFIGURE_TYPE")));
                _config.setConfigureVal(StrKit.toString(config.get("CONFIGURE_VAL")));
                _config.setFillChar(StrKit.toString(config.get("FILL_CHAR")));
                _config.setFillType(StrKit.toString(config.get("FILL_TYPE")));
                if (StrKit.isNotBlank(config.get("ITEM_LEN"))) {
                    _config.setItemLen(Integer.valueOf(StrKit.toString(config.get("ITEM_LEN"))));
                }
                if (StrKit.isNotBlank(config.get("MAX_ITEM_LEN"))) {
                    _config.setMaxItemLen(StrKit.toString(config.get("MAX_ITEM_LEN")));
                }

                _config.setItemValue(StrKit.toString(config.get("ITEM_VALUE")));
                _config.setStartNum(StrKit.toString(config.get("START_NUM")));
                _config.setStartReset(StrKit.toString(config.get("START_RESET")));

                mConfigList.add(_config);
            }
        }
        return mConfigList;
    }

    private List<Map<String, Object>> getBarcodeVarList() {
        if (barcodeVarList == null) {
            String sqlNew = " SELECT T1.ID,\r\n" + "        T1.BARCODE_TYPE,\r\n" + "        T1.VARIABLE_NAME,\r\n"
                    + "        T2.ORIGINAL_VALUE,\r\n" + "        T2.DISPLAY_VAL,\r\n"
                    + "        T2.SEQ, T1.DECIMAL_DIGITS,\r\n" + "        T1.DISPLAY_VAL_FIGURE\r\n"
                    + "   FROM T_CO_BARCODE_VARIABLES T1\r\n" + "   LEFT JOIN T_CO_BARCODE_VAL T2\r\n"
                    + "     ON T1.ID = T2.BV_ID\r\n" + "  WHERE T1.DATA_AUTH = ? \r\n";
            barcodeVarList = ServiceFacade.getDaoSupport().queryForMapList(sqlNew, new Object[]{dataAuth});
        }
        return barcodeVarList;
    }

    // 获取日期变量
    @SuppressWarnings("unchecked")
    private String getDateStr(String bvId) throws Exception {
        // ML_BARCODE_VAL
        // ML_BARCODE_VARIABLES
        // type：年 2,月 3,日 4
        // 获取当前年月日
        Calendar now = Calendar.getInstance();
        String year = now.get(Calendar.YEAR) + "";
        String month = (now.get(Calendar.MONTH) + 1) + "";
        String day = now.get(Calendar.DAY_OF_MONTH) + "";

        List<Map<String, Object>> _barCodeVarList = getBarcodeVarList();
        String returnVal = "";
        if (_barCodeVarList != null && _barCodeVarList.size() > 0) {
            List<Map<String, Object>> _subBarCodeVarList = _barCodeVarList.stream()
                    .filter(x -> bvId.equals(x.get("ID"))).collect(Collectors.toList());

            if (_subBarCodeVarList != null && _subBarCodeVarList.size() > 0) {
                String type = StrKit.toString(_subBarCodeVarList.get(0).get("BARCODE_TYPE"));
                String mapVal = "";
                if ("2".equals(type)) {
                    // 年
                    mapVal = year;
                } else if ("3".equals(type)) {
                    // 月
                    mapVal = month;
                } else if ("4".equals(type)) {
                    // 日
                    mapVal = day;
                }
                final String _mVal = mapVal;
                List<Map<String, Object>> _resultList = _subBarCodeVarList.stream()
                        .filter(x -> _mVal.equals(x.get("ORIGINAL_VALUE"))).collect(Collectors.toList());
                if (_resultList != null && _resultList.size() > 0) {
                    returnVal = _resultList.get(0).get("DISPLAY_VAL").toString();
                }
            }
        }
        if ("".equals(returnVal)) {
            BussLogger.projectError(this.getClass(), "获取日期变量错误,bvId:" + bvId);
            throw new Exception("获取日期变量错误");
        }
        return returnVal;
    }

    /**
     * 数据项配置的传入参数、或sql语句或存储过程，执行对应的内容并返回
     *
     * @param configureType 传入类型
     * @param dataSource    传入内容（空，sql，存储过程）
     * @param params        解析完成的参数
     * @return 解析处理后的结果
     * @throws BarcodeException
     */
    // 获取数据项
    @SuppressWarnings({"unchecked", "rawtypes"})
    private String getCodeSegment(String configureType, String dataSource, Map<String, String> params)
            throws Exception {
        String returnStr = "";
        List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
        dataSource = dataSource.toUpperCase(); // 转为大小
        dataSource = dataSource.replaceAll(";", "");
        if ("1".equals(configureType)) {// 传入参数，固定为M_PARAM
            if (params.containsKey("M_PARAM")) {
                returnStr = params.get("M_PARAM");
            }
        } else if ("2".equals(configureType)) {// 查询语句
            Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");// 查找{}内的参数
            Matcher matcher = pattern.matcher(dataSource);
            List<String> listParam = new LinkedList();
            while (matcher.find()) {
                String key = matcher.group();
                if (params.containsKey(key)) {
                    listParam.add(params.get(key));
                } else {
                    throw new Exception(MultilingualUtil.handleLanguage("SQL解析参数没有找到") + key);
                }
            }
            int size = listParam.size();
            Object[] objs = new Object[size];
            for (int i = 0; i < size; i++) {
                objs[i] = listParam.get(i);
            }
            dataSource = dataSource.replaceAll("\\{[^{}]+\\}", "?");// 正则表达式{}内的内容替换为?。
            itemList = ServiceFacade.getDaoSupport().queryForMapList(dataSource, objs);

            if (itemList.size() > 1) {
                BussLogger.projectError(this.getClass(), "数据源返回多笔数据");
                BussLogger.projectError(this.getClass(), dataSource);
                BussLogger.projectError(this.getClass(), objs);
                throw new Exception(MultilingualUtil.handleLanguage("数据源返回多笔数据"));
            } else if (itemList.size() == 0) {
                BussLogger.projectError(this.getClass(), "数据源查询无数据");
                BussLogger.projectError(this.getClass(), dataSource);
                BussLogger.projectError(this.getClass(), objs);
                throw new Exception(MultilingualUtil.handleLanguage("数据源查询无数据"));
            } else {
                Map<String, Object> tempMap = itemList.get(0);
                Iterator<Entry<String, Object>> i = tempMap.entrySet().iterator();
                Entry entry = i.next();
                returnStr = StrKit.toString(entry.getValue());
            }
        } else if ("3".equals(configureType)) {// 存储过程 必须包含RES
            String patcherStr = "";
            // 查找()内的内容
            Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
            Matcher matcher = pattern.matcher(dataSource);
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
                    return returnStr = "存储过程解析参数没有找到";
                }
            }
            // 替换()的内容为空
            dataSource = dataSource.replaceAll("\\([^{}]+\\)", "");
            int[] outMap = new int[]{Types.VARCHAR};
            Object[] relist = ServiceFacade.getDaoSupport().executeProcedure(dataSource, list.toArray(), outMap);
            // 结果
            String res = (String) relist[0];
            if (res.length() == 0) {
                throw new Exception(MultilingualUtil.handleLanguage("存储过程无返回值") + dataSource);
            } else if (relist.length > 1) {
                throw new Exception(MultilingualUtil.handleLanguage("存储过程输出多个值") + dataSource);
            } else if ("failure".equals(res)) {
                throw new Exception(MultilingualUtil.handleLanguage("存储过程返回值错误") + dataSource);
            } else {
                returnStr = res;
            }
        }
        return returnStr;
    }

    // 获取最終流水号
    @SuppressWarnings("unchecked")
    private String getLotNo(SnConfigDetailModel config, int lotNum) throws Exception {
        // ML_BARCODE_VAL
        // ML_BARCODE_VARIABLES
        String returnStr = "";
        List<Map<String, Object>> _barCodeVarList = getBarcodeVarList().stream()
                .filter(x -> x.get("ID").equals(config.getItemValue()))
                .sorted((x1, x2) -> Integer.valueOf(StrKit.toString(x1.get("SEQ"))) - Integer.valueOf(StrKit.toString(x2.get("SEQ"))))
                .collect(Collectors.toList());
        int len = _barCodeVarList.size();
        String chs[] = new String[len];
        {
            for (int i = 0; i < len; i++) {
                chs[i] = StrKit.toString((_barCodeVarList.get(i).get("DISPLAY_VAL")));
            }
        }
        StringBuilder sb = new StringBuilder();
        int decimalDigits = Integer.parseInt(StrKit.toString(_barCodeVarList.get(0).get("DECIMAL_DIGITS")));
     
        while (lotNum != 0) {
            sb.insert(0, chs[lotNum % decimalDigits]);
            lotNum = lotNum / decimalDigits;
        }
        returnStr = sb.toString();

        int strLen = returnStr.length();
        int tempLen = config.getItemLen();
        if (StrKit.isNotBlank(config.getMaxItemLen())) {
            Integer maxItemLen = Integer.valueOf(config.getMaxItemLen());
            if ( strLen > maxItemLen) {
                throw new Exception("流水号超出设置的位数");
            }

        } else if (strLen > tempLen) {
            throw new Exception("流水号超出设置的位数");

        } 
            if ("2".equals(config.getFillType())) {
                // 左填充
                String tempStr = "%" + tempLen + "s";
                returnStr = String.format(tempStr, returnStr).replace(' ', config.getFillChar().charAt(0));
            } else if ("3".equals(config.getFillType())) {
                // 右填充
                String tempStr = "%-" + tempLen + "s";
                returnStr = String.format(tempStr, returnStr).replace(' ', config.getFillChar().charAt(0));
            }
        
        return returnStr;
    }

    // 获取最大流水号
    @SuppressWarnings("unchecked")
    private int getMaxLotNum(String tempSn, String startNum) {
        List<String> lockData = new ArrayList<String>();
        List<String> lockUser = new ArrayList<String>();
        String infoId = "";
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null; // 流水码使用单独事务提交
        try {
            transactionStatus = transactionManager.getTransaction();
            lockData.add(tempSn);
            lockUser.add(userId);
            //if (lockData.isEmpty() || CommMethod.getLock(lockData, lockUser)) {
            String sql = "SELECT T.ID,T.MAX_NUM FROM T_CO_MID_SPLIT_SN T WHERE T.ITEM_SN=? AND T.DATA_AUTH=? ";
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, tempSn, dataAuth);
            if ((list == null) || list.isEmpty()) {
                int _startNum = StrKit.toInt(startNum, 1);
                //UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
                // 不存在 新增
                infoId = IdKit.getSortedID();
                int maxNum = _startNum - 1;
                CoMidSplitSn coMidSplitSn = new CoMidSplitSn();
                coMidSplitSn.setId(infoId);
                coMidSplitSn.setDataAuth(dataAuth);
                coMidSplitSn.setItemSn(tempSn);
                coMidSplitSn.setCreateTime(DateKit.currentTime());
                coMidSplitSn.setCreateUser(userId);
                coMidSplitSn.setMaxNum(StrKit.toString(maxNum));
                //coMidSplitSn.setDeptId(userPrincipal.getDeptId());
                ServiceFacade.getDaoSupport().insert(coMidSplitSn);

            } else {
                infoId = StrKit.toString(list.get(0).get("ID"));
            }
            //}
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            transactionManager.rollback(transactionStatus);
            BussLogger.productError(this.getClass(), "公共类更新流水号出错：" + e.getMessage());
            e.printStackTrace();
        } finally {
            //CommMethod.unLock(lockData, lockUser);
            // 利用数据库锁，防止生成条码重复
            CoMidSplitSn coMidSplitSn = new CoMidSplitSn();
            coMidSplitSn.setId(infoId);
            coMidSplitSn.setEditTime(DateKit.currentTime());
            String sql = "SELECT T.MAX_NUM FROM T_CO_MID_SPLIT_SN T WHERE T.ID = ? ";

            Map mMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{infoId});
            maxLotNo = Integer.valueOf((StrKit.toString(mMap.get("MAX_NUM"))));
            return maxLotNo;
        }
    }

    // 更新最大流水号
    @SuppressWarnings("unchecked")
    private void updateMaxLotNum(String tempSn) {
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null; // 流水码使用单独事务提交
        try {
            transactionStatus = transactionManager.getTransaction();
            CoMidSplitSn coMidSplitSn = new CoMidSplitSn();
            coMidSplitSn.setCreateTime(DateKit.currentTime());
            coMidSplitSn.setUserId(userId);
            coMidSplitSn.setDataAuth(dataAuth);
            coMidSplitSn.setMaxNum(String.valueOf(maxLotNo));
            String sql = "UPDATE T_CO_MID_SPLIT_SN T SET MAX_NUM=?,EDIT_USER=?,EDIT_TIME=? WHERE T.ITEM_SN=? AND T.DATA_AUTH=?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{maxLotNo, userId, DateKit.currentTime(), tempSn, dataAuth});
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            // TODO: handle exception
            transactionManager.rollback(transactionStatus);
        }
    }

    /**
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
}