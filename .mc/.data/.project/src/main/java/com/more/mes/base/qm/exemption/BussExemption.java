package com.more.mes.base.qm.exemption;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.exemption.vo.QmMaterialVo;
import moredev.defaultmodule.exemption.model.entity.QmExemptionInfo;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:20:02
 * @description
 */
public class BussExemption {

	/**
	 * 
	 * @Title: isExistExemptionAdd 
	 * @author cgc
	 * @date 2022年10月31日下午8:23:07
	 * @Description:免检配置新增唯一性校验
	 */
	public static void isExistExemptionAdd(String beginTtime, String endTime, String itemCode, String supplierId,
			String dataAuth) {
		// TODO Auto-generated method stub
		// String sql = "select COUNT(1) FROM T_CO_ERROR_CODE where ERROR_CODE=? AND
		// DATA_AUTH=? ";
		String sql = " 	\r\n" + "	select COUNT(1) from T_QM_EXEMPTION_INFO t where t.DATA_AUTH=?"
				+ " and   t.ITEM_CODE = ? and t.IS_CANCEL ='0' 		AND (\r\n"
				+ "	( t.END_TIME > to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.BEGIN_TIME <= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	OR ( t.END_TIME > to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.BEGIN_TIME <= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	OR ( t.END_TIME < to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.END_TIME >= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	OR ( t.BEGIN_TIME < to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.BEGIN_TIME >= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	)   and t.SUPPLIER_ID=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, dataAuth, itemCode, beginTtime, beginTtime, endTime, endTime, endTime,
				beginTtime, endTime, beginTtime, supplierId);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("免检配置已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @Title: isExistExemptionEdit 
	 * @author cgc
	 * @date 2022年10月31日下午8:23:23
	 * @Description:免检配置修改唯一性校验,除修改数据本身编码外唯一
	 */
	public static void isExistExemptionEdit(String beginTtime, String endTime, String itemCode, String supplierId,
			String dataAuth, String id) {
		// TODO Auto-generated method stubs
		String sql = " 	\r\n" + "	select COUNT(1) from T_QM_EXEMPTION_INFO t where t.DATA_AUTH=?"
				+ " and   t.ITEM_CODE = ? and t.IS_CANCEL ='0' 		AND (\r\n"
				+ "	( t.END_TIME > to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.BEGIN_TIME <= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	OR ( t.END_TIME > to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.BEGIN_TIME <= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	OR ( t.END_TIME < to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.END_TIME >= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	OR ( t.BEGIN_TIME < to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) AND t.BEGIN_TIME >= to_date ( ?, 'YYYY-MM-DD HH24:MI:SS' ) ) \r\n"
				+ "	)   and t.SUPPLIER_ID=? and id not in(?) ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, dataAuth, itemCode, beginTtime, beginTtime, endTime, endTime, endTime,
				beginTtime, endTime, beginTtime, supplierId, id); 
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("免检配置已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @Title: isLegalTime 
	 * @author cgc
	 * @date 2022年10月31日下午8:24:26
	 * @Description:校验开始时间不能大于结束时间
	 */
	public static void isLegalTime(String beginTtime, String endTime) {
		if (beginTtime.compareTo(endTime) > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("起始时间不能大于结束时间", "default_module"));
		}
	}

	/**
	 * 
	 * @Title: queryExemptionInfoById 
	 * @author cgc
	 * @date 2022年10月31日下午8:24:37
	 * @Description: 根据id查询免检配置信息
	 */
	public static QmExemptionInfo queryExemptionInfoById(String id) {

		QmExemptionInfo qmExemptionInfo = ServiceFacade.getDaoSupport().queryForBean(" SELECT\r\n"
				+ "	T.ITEM_CODE,T.APPLY_REASON,T.APPLY_BASIS,T.SUGGESTION,T.FILE_DISPLAY_NAME,T.ID,T.FILE_PATH,T1.NAME AS DATA_AUTH,T.DATA_AUTH AS DATA_AUTH_ID,"
				+ "	T4.NAME AS CREATE_USER," + "	to_char( T.CREATE_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS CREATE_TIME,"
				+ "	to_char( T.BEGIN_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS  BEGIN_TIME,"
				+ "	to_char( T.END_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS END_TIME," + "	T3.NAME AS EDIT_USER,"
				+ "	to_char( T.EDIT_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS EDIT_TIME," + "	T6.CODE AS IS_CANCEL,"
				+ "	T2.ITEM_NAME AS \"T2#ITEM_NAME\"," + "	T2.ITEM_SPEC AS \"T2#ITEM_SPEC\","
				+ "	T5.ID AS SUPPLIER_ID" + "   FROM"
				+ "	T_QM_EXEMPTION_INFO T LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE = T2.ITEM_CODE AND  T.DATA_AUTH = T2.DATA_AUTH "
				+ "	LEFT JOIN SY_DEPT T1 ON T.DATA_AUTH = T1.ID " + "	LEFT JOIN SY_USER T3 ON T.EDIT_USER = T3.ID"
				+ "	LEFT JOIN SY_USER T4 ON T.CREATE_USER = T4.ID"
				+ "   LEFT JOIN T_CO_SUPPLIER T5 ON T.SUPPLIER_ID =  T5.ID "
				+ "   LEFT JOIN SY_DICT_VAL T6 ON T.IS_CANCEL = T6.CODE AND T6.DICT_CODE ='YesOrNo' WHERE  T.ID = ?",
				new Object[] { id }, QmExemptionInfo.class);

		return qmExemptionInfo;

	}

	/**
	 * 
	 * @Title: showExemptionInfoById 
	 * @author cgc
	 * @date 2022年10月31日下午8:25:14
	 * @Description: 根据id查询免检配置本表数据,无关联
	 */
	public static QmExemptionInfo showExemptionInfoById(String id) {

		QmExemptionInfo qmExemptionInfo = ServiceFacade.getDaoSupport().queryForBean(
				" SELECT T.* FROM T_QM_EXEMPTION_INFO T WHERE  T.ID = ?", new Object[] { id }, QmExemptionInfo.class);

		return qmExemptionInfo;

	}

	/**
	 * 
	 * @Title: getQmMaterialVo 
	 * @author cgc
	 * @date 2022年10月31日下午8:25:44
	 * @Description:根据物料id查询物料相关信息
	 */
	public static QmMaterialVo getQmMaterialVo(String materiaCode, String dataAuth) {
		String selectSql = "SELECT T.ITEM_CODE,T.ITEM_SPEC,T.ITEM_NAME  FROM  T_CO_ITEM T  WHERE T.ID =? AND t.DATA_AUTH =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBean(selectSql, new Object[] { materiaCode, dataAuth }, QmMaterialVo.class);
	}

	/**
	 * 
	 * @Title: updateForDoRevoke 
	 * @author cgc
	 * @date 2022年10月31日下午8:27:46
	 * @Description:更新非空字段
	 */
	public static void updateForDoRevoke(QmExemptionInfo qmExemptionInfo) {
		// 更新非空字段
		ServiceFacade.getDaoSupport().update(qmExemptionInfo, true);

	}
}
