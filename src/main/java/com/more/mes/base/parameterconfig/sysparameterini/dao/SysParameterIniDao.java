package com.more.mes.base.parameterconfig.sysparameterini.dao;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.Format;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.parameterconfig.sysparameterini.vo.SysParameterIniVo;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.mes.util.db.EnumDbType;

/**
 * @Title 参数配置dao层
 * @Description 参数配置dao层
 * @ClassName SysParameterIniDao
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-5 yuqian 创建类
 */
public class SysParameterIniDao {
	private final Log log = LogFactory.getLog(this.getClass());
	private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * @Description 获取待删除的数据，排查是否有不能删除的数据
	 * @param ids
	 * @param dataAuth
	 * @return
	 */
	public List<SysParameterIni> getSysParameterIniListByIds(String ids) {
		String sql = "select id,vr_item,del_flag from T_SYS_PARAMETER_INI WHERE ID in (" + ids + ")";
		return daoSupport.queryForBeanList(sql, SysParameterIni.class);
	}

	/**
	 * @Description 删除参数配置
	 * @param ids
	 * @param dataAuth
	 * @return
	 */
	public void delSysParameterIniListByIds(String ids) {
		String sql = "delete from T_SYS_PARAMETER_INI where id in (" + ids + ")";
		daoSupport.executeSQL(sql);
	}

	/**
	 * @Description 项目编号判重
	 * @param vrClass  项目编号
	 * @param dataAuth
	 * @return
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-24 yuqian 创建方法
	 */
	public int CheckProjectCode(String vrClass, String dataAuth) {
		String sql = " SELECT count(1) FROM T_SYS_PARAMETER_INI WHERE DATA_AUTH = ? AND VR_CLASS=? ";
		return daoSupport.queryForInt(sql, new Object[] { dataAuth, vrClass });
	}

	/**
	 * @Description 根据id修改管控项值
	 * @param vrValue
	 * @param id
	 * @param userId
	 * @param date
	 */
	public void editSaveSysParameterIni(String vrValue, String id, String userId, Date date) {
		String sql = "UPDATE T_SYS_PARAMETER_INI SET EDIT_TIME = ?,EDIT_USER = ?,VR_VALUE = ? WHERE id = ?";
		daoSupport.executeSQL(sql, new Object[] { date, userId, vrValue, id });
	}

	/**
	 * @Description 卡片模板形式展示参数配置
	 * @param list
	 * @param dataAuth
	 * @return
	 * @throws ParseException
	 */
	public List<SysParameterIniVo> getSysParameterIniVoList(List<WhereDto> list, String dataAuth)
			throws ParseException {
		String sql = "select t.id,t.PRG_NAME,t1.VALUE prgNameValue,t.VR_CLASS,t.VR_TYPE,t2.VALUE vrTypeValue,t.VR_ITEM,"
				+ "t.VR_VALUE,t.VR_NAME,t.VR_DESC from T_SYS_PARAMETER_INI t left join SY_DICT_VAL t1 on "
				+ "t1.DICT_CODE = 'PRG_NAME' and t1.CODE = t.PRG_NAME left join SY_DICT_VAL t2 on "
				+ "t2.DICT_CODE = 'VR_TYPE' and t2.code = t.VR_TYPE where t.data_auth = :dataAuth";
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("dataAuth", dataAuth);
		if (list != null && list.size() > 0) {
			for (WhereDto whereDto : list) {
				if (StringUtils.isNoneBlank(whereDto.getPageSearchColNo())) {
					if (whereDto.getPageSearchColNo().trim().equals("createTime")) {
						String[] createTime = (String[]) whereDto.getPageSearchValue();
						if (StringUtils.isNotBlank(createTime[0])) {
							whereDto.setPageSearchCom(">=");
							String startTime = createTime[0];
							Format f = new SimpleDateFormat("yyyy-MM-dd");
							Date d = ((DateFormat) f).parse(startTime);
							Timestamp alarmEndTime = new Timestamp(d.getTime());
							whereDto.setPageSearchValue(alarmEndTime);
							paramMap.put("startTime", d);
							sql += " and t.create_time >= :startTime"; // + DataUtils.getWhereCaseByMap(whereDto,
																		// paramMap);
						}
						if (StringUtils.isNotBlank(createTime[1])) {
							whereDto.setPageSearchCom("<=");
							String endTime = createTime[1];
							Format f = new SimpleDateFormat("yyyy-MM-dd");
							Date d = ((DateFormat) f).parse(endTime);
							Timestamp alarmEndTime = new Timestamp(d.getTime());
							whereDto.setPageSearchValue(alarmEndTime);
							paramMap.put("endTime", d);
							sql += " and t.create_time <= :endTime";// + DataUtils.getWhereCaseByMap(whereDto,
																	// paramMap);
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("vrType")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sql += " and t.VR_TYPE " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("prgName")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sql += " and t.PRG_NAME " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("vrClass")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sql += " and t.VR_CLASS " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("vrItem")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sql += " and t.VR_ITEM " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}
				}
			}
		}
		sql += " order by t.create_time desc";
		return daoSupport.queryForBeanList(sql, paramMap, SysParameterIniVo.class);
	}

	/**
	 * @Description 根据id获取参数配置信息
	 * @param id
	 * @return
	 */
	public SysParameterIni getSysParameterIniById(String id) {
		String sql = "select * from T_SYS_PARAMETER_INI where id = ?";
		return daoSupport.queryForBean(sql, new Object[] { id }, SysParameterIni.class);
	}

	// 查询参数配置
	public List<Map<String, Object>> getParameterInfo(String ids) {
		String sql = "SELECT VR_CLASS,DEL_FLAG,PRG_NAME,VR_DESC,VR_FUNC,VR_ITEM,"
				+ "VR_TYPE,VR_VALUE FROM T_SYS_PARAMETER_INI WHERE id=? ";
		List<Map<String, Object>> caIdLists = daoSupport.queryForMapList(sql, new Object[] { ids });
		return caIdLists;
	}

	// 查询参数配置
	public List<Map<String, Object>> getParameterInfo(String vrClass, String dataAuth) {
		String sql = "SELECT VR_CLASS,DEL_FLAG,PRG_NAME,VR_DESC,VR_FUNC,VR_ITEM,"
				+ "VR_TYPE,VR_VALUE FROM T_SYS_PARAMETER_INI WHERE VR_CLASS=? and data_auth=? ";
		List<Map<String, Object>> caIdLists = daoSupport.queryForMapList(sql, new Object[] { vrClass, dataAuth });
		return caIdLists;
	}

	/**
	 * 根据参数编码获取参数信息
	 * 
	 * @return
	 */
	public SysParameterIni getParameterByVrClass(String vrClass, String dataAuth) {
		String sql = "SELECT * FROM T_SYS_PARAMETER_INI WHERE VR_CLASS=? AND DATA_AUTH=? ";
		List<SysParameterIni> queryForBeanList = daoSupport.queryForBeanList(sql, new Object[] { vrClass, dataAuth },
				SysParameterIni.class);
		if (CollectionUtils.isEmpty(queryForBeanList)) {
			return null;
		}
		return queryForBeanList.get(0);
	}

	public void delParameterInfo(String crClass, Map<String, String> countMaps) {
		String sql = "delete from T_SYS_PARAMETER_INI where VR_CLASS = ?";
		daoSupport.executeSQL(sql, new Object[] { crClass });
	}

	public void editParameterInfo(String vrClass, String dataAuth, String prgName, String vrType, String vrItem,
			String vrDesc, String vrName, String vrValue, String vrFlag, String delFlag, String vrMemo, String vrFunc,
			String vrDefValue) {

		// String sql = "select ID from T_SYS_PARAMETER_INI where VR_CLASS = ? and
		// DATA_AUTH = ? ";

		// Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] { vrClass,
		// dataAuth });

		String sql = "update T_SYS_PARAMETER_INI set PRG_NAME = ?,VR_TYPE = ?,VR_ITEM = ?,VR_DESC = ?,VR_NAME = ?,VR_VALUE = ?,"
				+ "VR_FLAG = ?,DEL_FLAG = ?,VR_MEMO = ?,VR_FUNC = ?,VR_DEF_VALUE = ? where VR_CLASS = ? and DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { prgName, vrType, vrItem, vrDesc, vrName, vrValue, vrFlag, delFlag,
				vrMemo, vrFunc, vrDefValue, vrClass, dataAuth });

	}

	public void editParameterInfo(String vrClass, String vrValue) {

		String sql = "update T_SYS_PARAMETER_INI set VR_VALUE =? where VR_CLASS=?";
		daoSupport.executeSQL(sql, new Object[] { vrValue, vrClass });

	}

	public void editParameterInfo(String vrClass, String vrValue, String dataAuth) {

		String sql = "update T_SYS_PARAMETER_INI set VR_VALUE =? where VR_CLASS=? AND DATA_AUTH=? ";
		daoSupport.executeSQL(sql, new Object[] { vrValue, vrClass, dataAuth });
	}

	// 查询配置数据
	public List<Map<String, Object>> configData(String dataAuth) {
		String sql = "select t.id,t.config_data from T_CO_CONFIG_DATA t where t.DATA_AUTH = ? ";
		List<Map<String, Object>> listData = daoSupport.queryForMapList(sql, new Object[] { dataAuth });
		return listData;
	}

	/**
	 * @Description: 定时器--保存参数配置
	 * @Param: mainDataAuth 该组织机构为新组织机构赋予参数配置
	 * @Param: dataAuth 新组织机构
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法 saveDataAuthBase
	 */
	public void saveDataAuthBase(String mainDataAuth, String dataAuth) {
		String insSql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = " INSERT INTO T_SYS_PARAMETER_INI " + " (ID, DEPT_ID,CREATE_USER,CREATE_TIME,EDIT_USER,EDIT_TIME,"
					+ " DATA_AUTH,DEL_FLAG,MODIFIED_DATE,MODIFIED_MAN,PRG_NAME,"
					+ " VR_CLASS,VR_DEF_VALUE,VR_DESC,VR_FLAG,VR_FUNC,VR_ITEM,"
					+ " VR_MEMO,VR_NAME,VR_ORDER,VR_TYPE,VR_VALUE) "
					+ " SELECT f_c_getnewid,DEPT_ID,CREATE_USER,NOW(),NULL,NULL,"
					+ " ?,DEL_FLAG,MODIFIED_DATE,MODIFIED_MAN,PRG_NAME,"
					+ " VR_CLASS,VR_DEF_VALUE,VR_DESC,VR_FLAG,VR_FUNC,VR_ITEM,"
					+ " VR_MEMO,VR_NAME,VR_ORDER,VR_TYPE,VR_VALUE" + " FROM T_SYS_PARAMETER_INI T "
					+ " WHERE T.DATA_AUTH=? " + " AND  NOT EXISTS( " + " select VR_CLASS"
					+ " from T_SYS_PARAMETER_INI T1 " + " where T1.DATA_AUTH=?" + " and T.VR_CLASS=T1.VR_CLASS ) ";

		} else {
			insSql = " INSERT INTO T_SYS_PARAMETER_INI " + " (ID, DEPT_ID,CREATE_USER,CREATE_TIME,EDIT_USER,EDIT_TIME,"
					+ " DATA_AUTH,DEL_FLAG,MODIFIED_DATE,MODIFIED_MAN,PRG_NAME,"
					+ " VR_CLASS,VR_DEF_VALUE,VR_DESC,VR_FLAG,VR_FUNC,VR_ITEM,"
					+ " VR_MEMO,VR_NAME,VR_ORDER,VR_TYPE,VR_VALUE) "
					+ " SELECT f_c_getnewid,DEPT_ID,CREATE_USER,SYSDATE,NULL,NULL,"
					+ " ?,DEL_FLAG,MODIFIED_DATE,MODIFIED_MAN,PRG_NAME,"
					+ " VR_CLASS,VR_DEF_VALUE,VR_DESC,VR_FLAG,VR_FUNC,VR_ITEM,"
					+ " VR_MEMO,VR_NAME,VR_ORDER,VR_TYPE,VR_VALUE" + " FROM T_SYS_PARAMETER_INI T "
					+ " WHERE T.DATA_AUTH=? " + " AND  NOT EXISTS( " + " select VR_CLASS"
					+ " from T_SYS_PARAMETER_INI T1 " + " where T1.DATA_AUTH=?" + " and T.VR_CLASS=T1.VR_CLASS ) ";
		}

		daoSupport.executeSQL(insSql, new Object[] { dataAuth, mainDataAuth, dataAuth });

	}

	/**
	 * @Description: 定时器--保存参数配置
	 * @Param: dataAuth 新组织机构
	 * @Param: list 参数配置初始数据集合
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法 saveDataAuthBase
	 */
	public void saveDataAuthBase(String dataAuth, List<SysParameterIni> list) {
		int count = 0;
		for (SysParameterIni parameterIni : list) {
			count = CheckProjectCode(dataAuth, parameterIni.getVrClass());
			if (count == 0) {
				saveParameter(parameterIni, dataAuth);
			}
		}

	}

	/**
	 * @Description: 参数配置-定时器添加初始数据
	 * @Param: parameterIni 参数配置实体类
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public void saveParameter(SysParameterIni parameterIni, String dataAuth) {
		try {
			String id = IdKit.fastSimpleUUID();
			parameterIni.setCreateTime(new Date());
			parameterIni.setDataAuth(dataAuth);
			parameterIni.setId(id);
			daoSupport.insert(parameterIni);
		} catch (Exception e) {
			log.error(e);
		}
	}

}