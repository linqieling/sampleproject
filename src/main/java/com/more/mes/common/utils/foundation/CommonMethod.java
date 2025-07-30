package com.more.mes.common.utils.foundation;

import java.io.File;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.file.FileUtil;

/**
 * @Title 基础公用类
 * @Description 基础公用类
 * @ClassName CommonMethod
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-4-7 yuqian 创建类
 */
public class CommonMethod {
	private static final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 根据路径删除指定的目录或文件，无论存在与否
	 * 
	 * @param sPath 要删除的目录或文件
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 * @return 删除成功返回 true，否则返回 false。
	 */
	public static boolean deleteFolder(String sPath) {
		boolean flag = false;
		File file = new File(sPath);
		// 判断目录或文件是否存在
		if (!file.exists()) { // 不存在返回 false
			return flag;
		} else {
			// 判断是否为文件
			if (file.isFile()) { // 为文件时调用删除文件方法
				return deleteFile(sPath);
			} else { // 为目录时调用删除目录方法
				return deleteDirectory(sPath);
			}
		}
	}

	/**
	 * @Description:删除单个文件
	 * @Param: sPath 路径
	 * @Return:flag true--成功 fales 失败
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public static boolean deleteFile(String sPath) {
		boolean flag = false;
		File file = new File(sPath);
		// 路径为文件且不为空则进行删除
		if (file.isFile() && file.exists()) {
			// file.delete();
			// flag = true;
			// 修改
			boolean isdel = file.delete();
			if (isdel) {
				flag = true;
			} else {
				flag = false;
			}
		}
		return flag;
	}

	/**
	 * 删除目录（文件夹）以及目录下的文件
	 * 
	 * @param sPath 被删除目录的文件路径
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 * @return 目录删除成功返回true，否则返回false
	 */
	public static boolean deleteDirectory(String sPath) {
		boolean flag = false;
		// 如果sPath不以文件分隔符结尾，自动添加文件分隔符
		if (!sPath.endsWith(File.separator)) {
			sPath = sPath + File.separator;
		}
		File dirFile = new File(sPath);
		// 如果dir对应的文件不存在，或者不是一个目录，则退出
		if (!dirFile.exists() || !dirFile.isDirectory()) {
			return false;
		}
		flag = true;
		// 删除文件夹下的所有文件(包括子目录)
		File[] files = dirFile.listFiles();
		for (int i = 0; i < files.length; i++) {
			// 删除子文件
			if (files[i].isFile()) {
				flag = deleteFile(files[i].getAbsolutePath());
				if (!flag)
					break;
			} // 删除子目录
			else {
				flag = deleteDirectory(files[i].getAbsolutePath());
				if (!flag)
					break;
			}
		}
		if (!flag)
			return false;
		// 删除当前目录
		if (dirFile.delete()) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * @Description:map key转为小写
	 * @Return:Map<String, Object>
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public static Map<String, Object> transformUpperCase(Map<String, Object> orgMap) {
		Map<String, Object> resultMap = new HashMap<String, Object>();

		if (orgMap == null || orgMap.isEmpty()) {
			return resultMap;
		}
		Set<String> keySet = orgMap.keySet();
		for (String key : keySet) {
			String newKey = key.toLowerCase();
			// newKey = newKey.replace("_", "");

			resultMap.put(newKey, orgMap.get(key));
		}

		return resultMap;
	}

	/**
	 * @Description: 获取参数编码vlaue值
	 * @Param: vrClass 参数编码
	 * @Param: dataAuth 组织机构
	 * @Return: queryList：返回value值
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 * 
	 */
	public static List<Map<String, Object>> getParameterInfo(String vrClass, String dataAuth,
			ModelRequestContext context) {
		String sql = "SELECT VR_VALUE FROM T_SYS_PARAMETER_INI WHERE 1=1 ";
		if (StringUtils.isNotBlank(vrClass)) {
			sql += " AND VR_CLASS = '" + vrClass + "' ";
		}
		if (StringUtils.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH = '" + dataAuth + "' ";
		}
		List<Map<String, Object>> queryList = context.getDaoSupport().queryForMapList(sql);
		return queryList;
	}

	/**
	 * @Description:获取scm-URL
	 * @Param: Map
	 * @return:String
	 * @throws getScmTemURL
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public static String getScmTemURL(Map<String, String> paramMap) {
		String nonceStr = UUID.randomUUID().toString();
		String timestamp = System.currentTimeMillis() / 1000 + "";
		String appId = paramMap.get("scmAppId");
		String model = paramMap.get("model");
		String method = paramMap.get("method");
		String scmUrl = paramMap.get("scmUrl");
		Map<String, String> map = new HashMap<>();
		map.put("timestamp", timestamp);
		map.put("nonce_str", nonceStr);
		map.put("app_id", appId);
		map.put("model", model);
		map.put("method", method);
		String sign = getSignature(paramMap.get("scmAppKey"), map);
		String link = scmUrl + "/http/interface.ms?model=" + model + "&method=" + method + "&timestamp=" + timestamp
				+ "&nonce_str=" + nonceStr + "&app_id=" + appId + "&sign=" + sign;
		return link;

	}

	/**
	 * 1、将<key, value>请求参数对按key进行字典升序排序，得到有序的参数对列表N
	 * 2、将列表N中的参数对按URL键值对的格式拼接成字符串，得到字符串T（如：key1=value1&key2=value2），URL键值拼接过程value部分需要URL编码，URL编码算法用大写字母，例如%E8，而不是小写%e8
	 * 3、将应用密钥以app_key为键名，组成URL键值拼接到字符串T末尾，得到字符串S（如：key1=value1&key2=value2&app_key=密钥)
	 * 4、对字符串S进行MD5运算，将得到的MD5值所有字符转换成大写，得到接口请求签名
	 *
	 * @param appKey
	 * @param paramMap
	 * @return
	 * @throws Exception
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public static String getSignature(String appKey, Map<String, String> paramMap) {
		Map<String, String> sortedParams = new TreeMap<>(paramMap);
		String temp = null;

		StringBuilder baseString = new StringBuilder();
		try {
			for (Entry<String, String> param : sortedParams.entrySet()) {
				temp = param.getKey().trim();
				if ("app_id".equals(temp) || "nonce_str".equals(temp) || "timestamp".equals(temp)
						|| "model".equals(temp) || "method".equals(temp)) {
					baseString.append(temp).append("=").append(URLEncoder.encode(param.getValue(), "UTF-8"))
							.append("&");

				}
			}
			if (baseString.length() > 0) {
				baseString.append("app_key=").append(appKey);
			}

			System.out.println(baseString);

			String sign = getMD5(baseString.toString());
			return sign.toUpperCase();
		} catch (Exception ex) {
			ex.printStackTrace();

			return null;
		}
	}

	// 获取MD5
	public static String getMD5(String stri) {
		char[] hexDigits = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

		byte[] btInput = stri.getBytes();
		MessageDigest mdInst = null;
		try {
			mdInst = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		mdInst.update(btInput);
		byte[] md = mdInst.digest();

		int j = md.length;
		char[] str = new char[j * 2];
		int k = 0;
		for (int i = 0; i < j; i++) {
			byte byte0 = md[i];
			str[(k++)] = hexDigits[(byte0 >>> 4 & 0xF)];
			str[(k++)] = hexDigits[(byte0 & 0xF)];
		}
		return new String(str);
	}

	/**
	 * @Description:base64字符串转化成图片
	 * @Param: base64 base64位字符串
	 * @Param: imgName 图片名称
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	@SuppressWarnings("unused")
	public static void base64ToFile(String filePath, String base64, String imgName) throws Exception {
		File file = null;
		// 创建文件目录
		String separator = File.separator;
		if (base64.indexOf(";base64,") != -1) {
			base64 = StringUtils.substring(base64, base64.indexOf(";base64,") + 8);
		}
		PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();

		FileUtil.saveFile(filePath + propertiesParamService.getProperty("SEPARATOR") + imgName, base64);
	}

	/**
	 * @Description:获取httpurl
	 * @Return:nowUrl -获取httpurl
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public static String getUrl(ModelRequestContext context) {
		// 项目名称
		String contextPath = context.getRequest().getContextPath();
		// 从项目名称开始的url:N2/fp/FpAction_mainFrameFp.ms
		String requestURI = context.getRequest().getRequestURI();
		// url路径
		StringBuffer urlPath = context.getRequest().getRequestURL();
		// 获取url路径:http://localhost:8088
		String nowUrl = urlPath.toString().replace(requestURI, "");
		return nowUrl;
	}
	
	/**
     * @Description: ajax返回弹窗
     * @Param: alertMsg 弹窗信息
     * @Return: map：弹窗信息，宽高，消息提示等
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
     */
    public static Map<String, String> msgPopData(String alertMsg) {
        Map<String, String> map = new HashMap<String, String>();
		PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();
        String title = propertiesParamService.getProperty("PROMPT_TITLE");
        String width = propertiesParamService.getProperty("constant.properties", "PROMPT_WIDTH");
        String height = propertiesParamService.getProperty("constant.properties", "PROMPT_HEIGHT");
        String time = propertiesParamService.getProperty("constant.properties", "PROMPT_TIME");
        map.put("title", title);
        map.put("width", width);
        map.put("height", height);
        map.put("time", time);
        map.put("alertMsg", alertMsg);
        return map;
    }
    
    /**
     * @Description:value转为大写
     * @Return:value
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
     */
    public static String transformLowerCase(String value)
    {
        if (StringUtils.isBlank(value))
        {
            return value;
        }
        return value.toUpperCase();
    }
    
    /**
     * @Description: 获取参数编码vlaue值
     * @Param: vrClass 参数编码
     * @Param: dataAuth 组织机构
     * @Return: queryList：返回value值
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-20 yuqian 创建方法
     * 
     */
    public static List<Map<String, Object>> getParameterInfo(String vrClass, String dataAuth) {
        String sql = "SELECT VR_VALUE FROM T_SYS_PARAMETER_INI WHERE 1=1 ";
        Map<String, Object> map = new HashMap<String, Object>();
        if (StringUtils.isNotBlank(vrClass)) {
            sql += " AND VR_CLASS=:vrClass ";
            map.put("vrClass", vrClass);
        }
        if (StringUtils.isNotBlank(dataAuth)) {
            sql += " AND DATA_AUTH=:dataAuth ";
            map.put("dataAuth", dataAuth);
        }
        List<Map<String, Object>> queryList = daoSupport.queryForMapList(sql, map);
        return queryList;
    }
    
    /**
     * @Description:根据编码查询数据字典的数据
     * @Param: dictCode 数据字典编码
     * @Return: poList 数据字典数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
     */
    public static List<Map<String, Object>> getDictVal(String dictCode ) {
        return getDictVal(dictCode, null);
    }

    /**
     * @Description:根据编码查询数据字典的数据
     * @Param: dictCode 数据字典编码
     * @Return: poList 数据字典数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
     */
    public static List<Map<String, Object>> getDictVal(String dictCode, Object code ) {

        return getDictVal(dictCode, new Object[]{code});
    }

    /**
     * @Description:根据编码查询数据字典的数据
     * @Param: dictCode 数据字典编码
     * @Return: poList 数据字典数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
     */
    public static List<Map<String, Object>> getDictVal(String dictCode, Object code[] ) {

        String dictValSql = "SELECT T.CODE,T.VALUE VAL FROM SY_DICT_VAL T WHERE T.DICT_CODE=:dictCode ";
        List<Map<String, Object>> poList;
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("dictCode", dictCode);
        if (null != code && code.length > 0) {
            if (code.length > 1) {
                dictValSql += " AND CODE IN ('" + StringUtils.join(code, "','") + "') ORDER BY T.DISP_INDX ";
            } else {
                if (code[0] != null && StringUtils.isBlank(code[0].toString())) {
                    dictValSql += " ORDER BY T.DISP_INDX";
                } else {
                    dictValSql += " AND CODE=:CODE ORDER BY T.DISP_INDX";
                    map.put("CODE", code[0]);
                }
            }
           
        } else {
            dictValSql += " ORDER BY T.DISP_INDX";

        }
        poList = daoSupport.queryForMapList(dictValSql, map);

        return poList;
    }
    
    /**
     * @Description: 获取组织机构信息
     * @Param: id 组织机构id
     * @Return: deptMap：组织机构信息
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-12 yuqian 创建方法
     */
    public static Map<String, Object> getDeptInfoById(String id) {
        String sql = " SELECT ID,NAME FROM SY_DEPT WHERE  ID=? ";

        Map<String, Object> deptMap = daoSupport.queryForMap(sql, new Object[]{id});

        return deptMap;

    }

    
    /**
     * @Description:获取操作类型 数据字典OPERATE_TYPE
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @return:Map
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     */
	public static Map<String, Object> getOperateTypeByDocNo(String docNo, String dataAuth) {
	      
	      String selSql=" SELECT T1.OPERATE_TYPE "
	          + " FROM T_WMS_DOC_TYPE T1 "
	          + " LEFT JOIN V_WMS_DOC_INFO T "
	          + " ON T1.TYPE_SN = T.DOC_TYPE "
	          + " AND T1.DATA_AUTH = T.DATA_AUTH " 
	          + " WHERE T.DOC_NO=? AND T.DATA_AUTH=? ";
	      
	      Map<String,Object> map = daoSupport.queryForMap(selSql, new Object[] {docNo,dataAuth});
	      
	      return map;
	    }


    /**
     * @Description: 将数据去空
     * @Param: typeSn 将要去空的数据
     * @Author: wzy
     * @ChangeLog: 2020-05-28 wzy 创建方法
     */
    public static String getToEmpty(String typeSn) {
        return StringUtils.isNotBlank(typeSn) ? typeSn.trim() : null;
    }

}
