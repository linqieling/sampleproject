package moredev.datacenter.kbcode.producecode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.kbcode.producecode.dao.ProductKbDao;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceDocInfo;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayItemNum;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayStatus;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayTime;


@Repository
public class ProductKbDaoImpl implements ProductKbDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<KbProduceDocInfo> getKbProduceDocInfo() {
		// TODO Auto-generated method stub
		List<KbProduceDocInfo> kbProduceDocInfos = daoSupport.findAll(KbProduceDocInfo.class);
		return kbProduceDocInfos;
	}

	@Override
	public void deleteKbProduceDocInfo(List<KbProduceDocInfo> kbProduceDocInfos) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbProduceDocInfos);
		
	}

	@Override
	public List<KbProduceDocInfo> getKbProduceDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DOC_NO,STATUS,PLAN_OUT_DATE,PICK_PRODUCT_STATUS,ITEM_TYPE_NUM,PICK_PRODUCT_TYPE_NUM,OVER_ITEM_TYPE_NUM,SUM_PLAN_QTY\r\n" + 
					"        ,IS_URGENT,AREA_ID,         \r\n" + 
					"       DECODE(SUM_PLAN_QTY, 0, 0, ROUND((SUM_HANDOVER_QTY / SUM_PLAN_QTY) * 100, 0)) AS PRODUCE_PERSEN\r\n" + 
					"  FROM (SELECT T.DOC_NO,\r\n" + 
					"                MAX(T2.VALUE) AS STATUS,\r\n" + 
					"                MAX(COALESCE(TO_CHAR(T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd') ， '暂无计划')) AS PLAN_OUT_DATE,\r\n" + 
					"                MAX(COALESCE(TO_CHAR(T.OUTSTOCK_DATE, 'yyyy-MM-dd'), '暂未拣货')) AS PICK_PRODUCT_STATUS,\r\n" + 
					"                MAX(T1.ITEMTYPENUM) ITEM_TYPE_NUM,\r\n" + 
					"                MAX(T1.OUTITEMTYPENUM) PICK_PRODUCT_TYPE_NUM,\r\n" + 
					"                MAX(T1.OVERITEMTYPENUM) OVER_ITEM_TYPE_NUM,\r\n" + 
					"                COALESCE(SUM(T1.SUM_PLAN_QTY),0) SUM_PLAN_QTY,\r\n" + 
					"                COALESCE(SUM(T1.SUM_HANDOVER_QTY), 0) SUM_HANDOVER_QTY,\r\n" + 
					"                MAX(T.IS_URGENT) IS_URGENT,\r\n" + 
					"                MAX(T3.ID) AREA_ID\r\n" + 
					"           FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"           LEFT JOIN (SELECT WH_ID,\r\n" + 
					"                            OUTSTOCK_DOC_ID,\r\n" + 
					"                            DATA_AUTH,\r\n" + 
					"                            COUNT(ITEM_CODE_ID) AS ITEMTYPENUM,\r\n" + 
					"                            COUNT((CASE\r\n" + 
					"                                      WHEN OUT_QTY > 0 THEN\r\n" + 
					"                                       OUTSTOCK_DOC_ID\r\n" + 
					"                                  END)) AS OUTITEMTYPENUM,\r\n" + 
					"                            COUNT(CASE\r\n" + 
					"                                      WHEN HANDOVER_QTY >= PLAN_QTY THEN\r\n" + 
					"                                       OUTSTOCK_DOC_ID\r\n" + 
					"                                  END) AS OVERITEMTYPENUM,\r\n" + 
					"                            SUM(T11.PLAN_QTY) SUM_PLAN_QTY,\r\n" + 
					"                            SUM(T11.HANDOVER_QTY) SUM_HANDOVER_QTY\r\n" + 
					"                       FROM T_WMS_OUTSTOCK_ITEM T11\r\n" + 
					"                      GROUP BY WH_ID, OUTSTOCK_DOC_ID, DATA_AUTH) T1\r\n" + 
					"             ON T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"            AND T.ID = T1.OUTSTOCK_DOC_ID\r\n" + 
					"           LEFT JOIN SY_DICT_VAL T2\r\n" + 
					"             ON T.DOC_STATUS = T2.CODE\r\n" + 
					"            AND T2.DICT_CODE = 'DOC_STATUS'\r\n" + 
					"           LEFT JOIN T_WMS_AREA T3\r\n" + 
					"             ON T3.ID = T1.WH_ID\r\n" + 
					"          WHERE T.DATA_AUTH = ?\r\n" + 
					"         AND T.DOC_TYPE = 'DJ11'\r\n" + 
					"       AND T.DOC_STATUS != '3'\r\n" + 
					"       AND T.PLAN_OUTSTOCK_DATE IS NOT NULL\r\n" + 
					//"          AND T3.ID =?\r\n" + 
					"          GROUP BY T.DOC_NO\r\n" + 
					"     ) A\r\n" + 
					"" ;
		} else {
			sql = "SELECT DOC_NO,STATUS,PLAN_OUT_DATE,PICK_PRODUCT_STATUS,ITEM_TYPE_NUM,PICK_PRODUCT_TYPE_NUM,OVER_ITEM_TYPE_NUM,SUM_PLAN_QTY,IS_URGENT,AREA_ID,\r\n" + 
					"			CASE WHEN SUM_PLAN_QTY = 0 THEN 0 ELSE ROUND((SUM_HANDOVER_QTY / SUM_PLAN_QTY ) * 100, 0) END AS PRODUCE_PERSEN\r\n" + 
					"  FROM (SELECT T.DOC_NO,\r\n" + 
					"                MAX(T2.VALUE) AS STATUS,\r\n" + 
					"                MAX(COALESCE(TO_CHAR(T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd'), '暂无计划')) AS PLAN_OUT_DATE,\r\n" + 
					"                MAX(COALESCE(TO_CHAR(T.OUTSTOCK_DATE, 'yyyy-MM-dd'), '暂未拣货')) AS PICK_PRODUCT_STATUS,\r\n" + 
					"                MAX(T1.ITEMTYPENUM) ITEM_TYPE_NUM,\r\n" + 
					"                MAX(T1.OUTITEMTYPENUM) PICK_PRODUCT_TYPE_NUM,\r\n" + 
					"                MAX(T1.OVERITEMTYPENUM) OVER_ITEM_TYPE_NUM,\r\n" + 
					"                COALESCE(SUM(T1.SUM_PLAN_QTY),0) SUM_PLAN_QTY,\r\n" + 
					"                COALESCE(SUM(T1.SUM_HANDOVER_QTY), 0) SUM_HANDOVER_QTY,\r\n" + 
					"                MAX(T.IS_URGENT) IS_URGENT,\r\n" + 
					"                MAX(T3.ID) AREA_ID\r\n" + 
					"           FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"           LEFT JOIN (SELECT WH_ID,\r\n" + 
					"                            OUTSTOCK_DOC_ID,\r\n" + 
					"                            DATA_AUTH,\r\n" + 
					"                            COUNT(ITEM_CODE_ID) AS ITEMTYPENUM,\r\n" + 
					"                            COUNT((CASE\r\n" + 
					"                                      WHEN OUT_QTY > 0 THEN\r\n" + 
					"                                       OUTSTOCK_DOC_ID\r\n" + 
					"                                  END)) AS OUTITEMTYPENUM,\r\n" + 
					"                            COUNT(CASE\r\n" + 
					"                                      WHEN HANDOVER_QTY >= PLAN_QTY THEN\r\n" + 
					"                                       OUTSTOCK_DOC_ID\r\n" + 
					"                                  END) AS OVERITEMTYPENUM,\r\n" + 
					"                            SUM(T11.PLAN_QTY) SUM_PLAN_QTY,\r\n" + 
					"                            SUM(T11.HANDOVER_QTY) SUM_HANDOVER_QTY\r\n" + 
					"                       FROM T_WMS_OUTSTOCK_ITEM T11\r\n" + 
					"                      GROUP BY WH_ID, OUTSTOCK_DOC_ID, DATA_AUTH) T1\r\n" + 
					"             ON T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"            AND T.ID = T1.OUTSTOCK_DOC_ID\r\n" + 
					"           LEFT JOIN SY_DICT_VAL T2\r\n" + 
					"             ON T.DOC_STATUS = T2.CODE\r\n" + 
					"            AND T2.DICT_CODE = 'DOC_STATUS'\r\n" + 
					"           LEFT JOIN T_WMS_AREA T3\r\n" + 
					"             ON T3.ID = T1.WH_ID\r\n" + 
					"          WHERE T.DATA_AUTH = ?\r\n" + 
					"         AND T.DOC_TYPE = 'DJ11'\r\n" + 
					"       AND T.DOC_STATUS != '3'\r\n" + 
					"       AND T.PLAN_OUTSTOCK_DATE IS NOT NULL\r\n" + 
					"          AND T3.ID =?\r\n" + 
					"          GROUP BY T.DOC_NO\r\n" + 
					"     ) A\r\n" + 
					"";
		}//, areaId
		List<KbProduceDocInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },KbProduceDocInfo.class);
		return list;
	}

	@Override
	public void addKbProduceDocInfo(List<KbProduceDocInfo> kbReceiveDocInfos) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbReceiveDocInfos);
	}

	@Override
	public List<KbProduceTodayStatus> getKbProduceTodayStatus() {
		// TODO Auto-generated method stub
		List<KbProduceTodayStatus> kbProduceTodayStatus = daoSupport.findAll(KbProduceTodayStatus.class);
		return kbProduceTodayStatus;
	}

	@Override
	public void deleteKbProduceTodayStatus(List<KbProduceTodayStatus> kbProduceTodayStatuList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbProduceTodayStatuList);
	}

	@Override
	public List<KbProduceTodayStatus> getKbProduceTodayStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT T1.VALUE AS DATA_NAME, COUNT(0) AS DATA_VALUE, MAX(T3.ID) AREA_ID\r\n" + 
					"  FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					" INNER JOIN SY_DICT_VAL T1\r\n" + 
					"    ON T.DOC_STATUS = T1.CODE\r\n" + 
					"   AND DICT_CODE = 'DOC_STATUS'\r\n" + 
					"  LEFT JOIN (SELECT OUTSTOCK_DOC_ID,WH_ID FROM T_WMS_OUTSTOCK_ITEM GROUP BY OUTSTOCK_DOC_ID,WH_ID) T2\r\n" + 
					"    ON T.ID = T2.OUTSTOCK_DOC_ID\r\n" + 
					"  LEFT JOIN T_WMS_AREA T3\r\n" + 
					"    ON T3.ID = T2.WH_ID\r\n" + 
					" WHERE T.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"   AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"   AND DOC_TYPE = 'DJ11'\r\n" + 
					"   AND T.DATA_AUTH =?\r\n" + 
					//"   AND T3.ID =?\r\n" + 
					" GROUP BY T1.VALUE" ;
		} else {
			sql = " SELECT T1.VALUE AS DATA_NAME, COUNT(0) AS DATA_VALUE, MAX(T3.ID) AREA_ID\r\n" + 
					"			 FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"			INNER JOIN SY_DICT_VAL T1\r\n" + 
					"				 ON T.DOC_STATUS = T1.CODE\r\n" + 
					"				AND DICT_CODE = 'DOC_STATUS'\r\n" + 
					"			 LEFT JOIN (SELECT OUTSTOCK_DOC_ID,WH_ID FROM T_WMS_OUTSTOCK_ITEM GROUP BY OUTSTOCK_DOC_ID,WH_ID) T2\r\n" + 
					"				 ON T.ID = T2.OUTSTOCK_DOC_ID\r\n" + 
					"			 LEFT JOIN T_WMS_AREA T3\r\n" + 
					"				 ON T3.ID = T2.WH_ID\r\n" + 
					"			WHERE T.PLAN_OUTSTOCK_DATE >= now()::date\r\n" + 
					"				AND T.PLAN_OUTSTOCK_DATE < now()::date + INTERVAL '1DAY'\r\n" + 
					"				AND DOC_TYPE = 'DJ11'\r\n" + 
					"				AND T.DATA_AUTH =?\r\n" + 
					"				AND T3.ID = ?\r\n" + 
					"			GROUP BY T1.VALUE";
		}//, areaId
		List<KbProduceTodayStatus> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },KbProduceTodayStatus.class);
		return list;
	}

	@Override
	public void addKbProduceTodayStatus(List<KbProduceTodayStatus> kbProduceTodayStatus) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbProduceTodayStatus);
	}

	@Override
	public List<KbProduceTodayItemNum> getKbProduceTodayItemNum() {
		// TODO Auto-generated method stub
		List<KbProduceTodayItemNum> kbProduceTodayItemNums = daoSupport.findAll(KbProduceTodayItemNum.class);
		return kbProduceTodayItemNums;
	}

	@Override
	public void deleteKbProduceTodayItemNum(List<KbProduceTodayItemNum> kbProduceTodayItemNumList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbProduceTodayItemNumList);
	}

	@Override
	public List<KbProduceTodayItemNum> getKbProduceTodayItemNumByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DATA_NAME, DATA_VALUE,AREA_ID \r\n" + 
					"            FROM (SELECT T2.ITEM_CODE DATA_NAME, SUM(T.OUT_QTY) AS DATA_VALUE, MIN(T.CREATE_TIME) CREATE_TIME,MAX(T3.ID) AREA_ID \r\n" + 
					"                    FROM T_WMS_OUTSTOCK_ITEM T \r\n" + 
					"                    LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n" + 
					"                      ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + 
					"                    LEFT JOIN T_CO_ITEM T2 \r\n" + 
					"                      ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"                    LEFT JOIN T_WMS_AREA T3 \r\n" + 
					"                      ON T.WH_ID = T3.ID \r\n" + 
					"                    LEFT JOIN T_WMS_OUTSTOCK_DETAIL T4\r\n" + 
					"                    ON T4.ITEM_ID = T.ID\r\n "	+			
					"                   WHERE T4.CREATE_TIME >=TRUNC(SYSDATE) \r\n" + 
					"                     AND T4.CREATE_TIME < TRUNC(SYSDATE) + 1 \r\n" + 
					"                     AND T.DATA_AUTH = ? \r\n" + 
					"                     AND T1.DOC_TYPE = 'DJ11' \r\n" + 
					"                     AND T.OUT_QTY IS NOT NULL \r\n" + 
					//"                     AND T3.ID =?\r\n" + 
					"                   GROUP BY T2.ITEM_CODE \r\n" + 
					"                   ORDER BY SUM(T.OUT_QTY) DESC, MIN(T.CREATE_TIME) DESC) A \r\n" + 
					"           WHERE ROWNUM = 5";
		} else {
			sql = " SELECT DATA_NAME, DATA_VALUE,AREA_ID \r\n" + 
					"		FROM (SELECT T2.ITEM_CODE DATA_NAME, SUM(T.OUT_QTY) AS DATA_VALUE, MIN(T.CREATE_TIME) CREATE_TIME,MAX(T3.ID) AREA_ID \r\n" + 
					"						FROM T_WMS_OUTSTOCK_ITEM T \r\n" + 
					"						LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n" + 
					"							ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + 
					"						LEFT JOIN T_CO_ITEM T2 \r\n" + 
					"							ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"						LEFT JOIN T_WMS_AREA T3 \r\n" + 
					"							ON T.WH_ID = T3.ID \r\n" + 
					"                        LEFT JOIN T_WMS_OUTSTOCK_DETAIL T4\r\n" + 
					"                         ON T4.ITEM_ID = T.ID\r\n "	+			
					"					 WHERE T4.CREATE_TIME >=now()::date \r\n" + 
					"						 AND T4.CREATE_TIME < now()::date + INTERVAL '1DAY' \r\n" + 
					"						 AND T.DATA_AUTH = ? \r\n" + 
					"						 AND T1.DOC_TYPE = 'DJ11' \r\n" + 
					"						 AND T.OUT_QTY IS NOT NULL \r\n" + 
					"						 AND T3.ID =?\r\n" + 
					"					 GROUP BY T2.ITEM_CODE \r\n" + 
					"					 ORDER BY SUM(T.OUT_QTY) DESC, MIN(T.CREATE_TIME) DESC) A \r\n" + 
					"		LIMIT 5";
		}//, areaId
		List<KbProduceTodayItemNum> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },KbProduceTodayItemNum.class);
		return list;
	}

	@Override
	public void addKbProduceTodayItemNum(List<KbProduceTodayItemNum> kbProduceTodayItemNums) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbProduceTodayItemNums);
	}

	@Override
	public List<KbProduceTodayTime> getKbProduceTodayTimem() {
		// TODO Auto-generated method stub
		List<KbProduceTodayTime> kbProduceTodayTimes = daoSupport.findAll(KbProduceTodayTime.class);
		return kbProduceTodayTimes;
	}

	@Override
	public void deleteKbProduceTodayTime(List<KbProduceTodayTime> kbProduceTodayTimeList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbProduceTodayTimeList);
	}

	@Override
	public List<KbProduceTodayTime> getKbProduceTodayTimeByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT  \n" + 
					"      DOC_NO AS DATA_NAME, \n" + 
					"      CASE  \n" + 
					"          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) *24,2),0.00) \n" + 
					"          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME)*24,2),0.00) \n" + 
					"      END AS DATA_VALUE \n" + 
					"  FROM ( \n" + 
					"      SELECT \n" + 
					"          T1.DOC_NO, \n" + 
					"          MAX(T.CREATE_TIME) MAX_TIME, \n" + 
					"          MIN(T.CREATE_TIME) MIN_TIME, \n" + 
					"          MAX((SELECT SUM(COALESCE(TO_NUMBER(T3.PLAN_QTY),0)) FROM t_wms_OUTSTOCK_item t3 WHERE T3.DOC_NO =T.DOC_NO AND T3.DATA_AUTH=T.DATA_AUTH)) AS PLAN_QTY, \n" + 
					"          MAX((SELECT SUM(COALESCE(TO_NUMBER(T4.out_qty),0)) FROM t_wms_OUTSTOCK_item t4 WHERE T4.DOC_NO =T.DOC_NO AND T4.DATA_AUTH=T.DATA_AUTH)) AS HANDOVER_QTY \n" + 
					"      FROM T_WMS_OUTSTOCK_DETAIL T  \n" + 
					"      LEFT JOIN T_WMS_OUTSTOCK_DOC T1 ON T.DOC_NO =T1.DOC_NO AND T.DATA_AUTH=T1.DATA_AUTH\n" + 
					"      LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID \n" + 
					"      WHERE T1.DOC_TYPE = 'DJ11'  \n" + 
					"           AND T.CREATE_TIME >= trunc(sysdate)\n" + 
					"           AND T.CREATE_TIME < trunc(sysdate)+1\n" + 
					"           AND T.DATA_AUTH =? \n" + 
					//"           AND T2.ID =?  \n" + 
					"      GROUP BY T1.DOC_NO \n" + 
					"      ORDER BY CASE  \n" + 
					"          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) / 3600,2),0.00) \n" + 
					"          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME) / 3600,2),0.00) \n" + 
					"      END DESC \n" + 
					"  ) A \n" + 
					"   WHERE ROWNUM <=5 ";
		} else {
			sql = "SELECT  \r\n" + 
					"   DOC_NO AS DATA_NAME, \r\n" + 
					"  CASE  \r\n" + 
					"  WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND(EXTRACT(EPOCH FROM (NOW() - MIN_TIME))::NUMERIC / 3600,2),0.00) \r\n" + 
					"     ELSE COALESCE(ROUND(EXTRACT(EPOCH FROM (MAX_TIME - MIN_TIME))::NUMERIC / 3600,2),0.00) \r\n" + 
					"     END AS DATA_VALUE\r\n" + 
					"   FROM ( \r\n" + 
					"     SELECT \r\n" + 
					"      T1.DOC_NO, \r\n" + 
					"     MAX(T.CREATE_TIME) MAX_TIME, \r\n" + 
					"     MIN(T.CREATE_TIME) MIN_TIME, \r\n" + 
					"    MAX((SELECT SUM(COALESCE(T3.PLAN_QTY::NUMERIC,0)) FROM t_wms_OUTSTOCK_item t3 WHERE T3.DOC_NO =T.DOC_NO AND T3.DATA_AUTH=T.DATA_AUTH)) AS PLAN_QTY, \r\n" + 
					"      MAX((SELECT SUM(COALESCE(T4.out_qty::NUMERIC,0)) FROM t_wms_OUTSTOCK_item t4 WHERE T4.DOC_NO =T.DOC_NO AND T4.DATA_AUTH=T.DATA_AUTH)) AS   HANDOVER_QTY \r\n" + 
					"     FROM T_WMS_OUTSTOCK_DETAIL T  \r\n" + 
					"   LEFT JOIN T_WMS_OUTSTOCK_DOC T1 ON T.DOC_NO =T1.DOC_NO AND T.DATA_AUTH=T1.DATA_AUTH\r\n" + 
					"   LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID \r\n" + 
					"   WHERE T1.DOC_TYPE = 'DJ11'  \r\n" + 
					"     AND T.CREATE_TIME >= now()::DATE \r\n" + 
					"      AND T.CREATE_TIME < now()::DATE + INTERVAL '1DAY'       \r\n" + 
					"     AND T.DATA_AUTH =?  \r\n" + 
					"      AND T2.ID =? \r\n" + 
					"     GROUP BY T1.DOC_NO \r\n" + 
					"    ) AS A \r\n" + 
					"    ORDER BY DATA_VALUE DESC \r\n" + 
					"  LIMIT 5";
		}//, areaId
		List<KbProduceTodayTime> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },KbProduceTodayTime.class);
		return list;
	}

	@Override
	public void addKbProduceTodayTime(List<KbProduceTodayTime> kbProduceTodayTimes) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbProduceTodayTimes);
	}

}
