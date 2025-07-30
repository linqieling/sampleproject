package com.more.mes.base.snconfigure.func.config;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

public class PackTacticsConnectDao {

	/**
	 * @Description 删除模板时校验模板是否已使用
	 * @param labelId     标签模板id
	 * @param snCheckRule 校验规则ID
	 * @param snGenRule   生成规则ID
	 * @return
	 */
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	public int checkLabelId(String labelId, String snCheckRule, String snGenRule) {

		String sql = "select count(1) from t_pack_tactics_detail where ";
		if (StringUtils.isNotBlank(labelId)) {
			sql += "label_id = '" + labelId + "'";
		}
		if (StringUtils.isNotBlank(snCheckRule)) {
			sql += "sn_check_rule = '" + snCheckRule + "'";
		}
		if (StringUtils.isNotBlank(snGenRule)) {
			sql += "sn_gen_rule = '" + snGenRule + "'";
		}
		return daoSupport.queryForInt(sql);
	}

	/**
	 * @Description: 获取主表数据
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 *
	 */
	public Map<String, Object> getTacticsInfoBySn(String dataAuth, String tacticsCode) {
		String codeSql="SELECT MIX_PACK FROM T_PACK_TACTICS_INFO WHERE TACTICS_CODE = ? AND DATA_AUTH = ? ROWNUM =1";
		return daoSupport.queryForMap(codeSql, new Object[] { tacticsCode,dataAuth });
	}
}
