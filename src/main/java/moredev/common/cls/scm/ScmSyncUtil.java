package moredev.common.cls.scm;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description: SCM同步工具类
 * @version 1.0
 * @author hqj
 * @date 2022年11月21日 下午2:13:39
 */
public class ScmSyncUtil {

	/**
	 * 
	 * @Description:获取对应组织机构的SCM系统的AppId
	 * @author hqj
	 * @date 2022年11月21日 下午2:49:30
	 * @param dataAuth
	 * @return
	 */
	public static String getScmAppId(String dataAuth) {
		return getVrValueByVrClass(dataAuth, "G012");
	}

	/**
	 * 
	 * @Description:获取对应组织机构的SCM系统访问前缀
	 * @author hqj
	 * @date 2022年11月21日 下午2:50:34
	 * @param dataAuth
	 * @return
	 */
	public static String getScmUrlPrefix(String dataAuth) {
		return getVrValueByVrClass(dataAuth, "G009");
	}

	/**
	 * 
	 * @Description:获取对应组织机构的SCM系统对应的摩尔号
	 * @author hqj
	 * @date 2022年11月21日 下午3:01:12
	 * @param dataAuth
	 * @return
	 */
	public static String getScmEnterpriseCode(String dataAuth) {
		return getVrValueByVrClass(dataAuth, "G010");
	}

	/**
	 * 
	 * @Description:获取对应组织机构的SCM系统对应的AppKey
	 * @author hqj
	 * @date 2022年11月21日 下午3:02:47
	 * @param dataAuth
	 * @return
	 */
	public static String getScmAppKey(String dataAuth) {
		return getVrValueByVrClass(dataAuth, "G013");
	}

	private static SysParameterIni getSysParameterIni(String dataAuth, String vrClass) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT * FROM T_SYS_PARAMETER_INI WHERE DATA_AUTH = ? AND VR_CLASS = ?";
		SysParameterIni sysParameterIni = daoSupport.queryForBean(selectSql, new Object[] { dataAuth, vrClass },
				SysParameterIni.class);
		return sysParameterIni;
	}

	private static String getVrValueByVrClass(String dataAuth, String vrClass) {
		String result = "";
		SysParameterIni sysParameterIni = getSysParameterIni(dataAuth, vrClass);
		if (null != sysParameterIni) {
			result = sysParameterIni.getVrValue();
		}
		return result;
	}
}

