package moredev.common.cls.commonmode;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.enums.Scope;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.led.executor.Shelfexecutor;

import moredev.pdainfo.pdahttp.model.entity.PdaHttpLog;
import morewis.tools.PDAPrint;

public class CommonMethod {

	private static final Logger logger = LoggerFactory.getLogger(CommonMethod.class);
	
	private   String languageType = "zh_CN";

	static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	
	
	public String getLanguageType() {
		return languageType;
	}

	public void setLanguageType(String languageType) {
		this.languageType = languageType;
	}

	/**
	  * 添加接口日志--post表单提交格式(需要有用户id和组织机构)
	 * @param url 请求url
	 * @param ip
	 * @param port 端口
	 * @param userId 登陆用户名ID
	 * @param dataAuth 组织机构
	 * @param requestInfo 请求信息
	 * @param responseInfo 返回结果
	 * @param request 
	 */
	public static void addPostLog(String userId,String dataAuth,String url,String ip,int port,String requestInfo,String responseInfo,HttpServletRequest request) {
		
		PdaHttpLog log=new PdaHttpLog();
		String sql="SELECT t.BELONG_DEPT_ID from  SY_DATA_AUTH t  WHERE t.USER_ID=? and t.DEPT_ID=? ";
		List<Map<String, Object>> list  = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {userId,dataAuth});
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		if (list!=null && list.size()>0) {
			log.setDeptId(list.get(0).get("BELONG_DEPT_ID").toString());
		}
		
		log.setDataAuth(dataAuth);
		log.setId(StrKit.uuid());
		log.setCreateUser(userId);
		log.setCreateTime(DateKit.currentTime());
		log.setIp(ip);
		log.setPort(new BigDecimal(port));
		log.setReqdata(requestInfo);
		log.setUrl(url);
		log.setResdata(responseInfo);
		ServiceFacade.getDaoSupport().insert(log);
	}

	/**
	 * 添加接口日志--post表单提交格式
	 * 
	 * @param url          请求url
	 * @param ip
	 * @param port         端口
	 * @param name         登陆用户名
	 * @param dataAuth     组织机构
	 * @param requestInfo  请求信息
	 * @param responseInfo 返回结果
	 * @param request
	 */
	public static void addLogForPost(String url, String ip, int port, String requestInfo, String responseInfo,
			HttpServletRequest request) {

		PdaHttpLog log = new PdaHttpLog();
		String parmaArray[] = requestInfo.split("&");
		for (int i = 0; i < parmaArray.length; i++) {
			String valueArray[] = parmaArray[i].split("=");
			if (valueArray[0].equals("dataAuth")) {
				log.setDataAuth(valueArray.length > 1 ? valueArray[1] : "");
			}

			if (valueArray[0].equals("userId")) {
				log.setCreateUser(valueArray.length > 1 ? valueArray[1] : "");
			}

			if (valueArray[0].equals("deptId")) {
				log.setDeptId(valueArray.length > 1 ? valueArray[1] : "");
			}
		}

		log.setId(StrKit.uuid());
		log.setCreateTime(DateKit.currentTime());
		log.setIp(ip);
		log.setPort(new BigDecimal(port));
		log.setReqdata(requestInfo);
		log.setUrl(url);
		log.setResdata(responseInfo);
		ServiceFacade.getDaoSupport().insert(log);
	}

	/**
	 * 添加接口日志--json格式
	 * 
	 * @param userName     用户名
	 * @param userId       用户ID
	 * @param dataAuth     组织机构
	 * @param ip
	 * @param port         端口
	 * @param requestInfo  请求信息
	 * @param url          请求url
	 * @param responseInfo 返回结果
	 */
	public static void addLog(String url, String ip, int port, String requestInfo, String responseInfo) {
		Map<String, String> requestMap = JsonKit.jsonToMap(requestInfo, String.class, String.class);
		PdaHttpLog log = new PdaHttpLog();
		log.setId(StrKit.uuid());
		log.setCreateUser(StrKit.toString(requestMap.get("userId")));
		if (StrKit.toString(requestMap.get("deptId")) == null || StrKit.toString(requestMap.get("deptId")).equals("")) {
			String sql = "SELECT dept_id from sy_user WHERE id=?";
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { StrKit.toString(requestMap.get("userId")) });
			if (list != null && list.size() > 0) {
				log.setDeptId(list.get(0).get("dept_id").toString());
			}
		} else {
			log.setDeptId(StrKit.toString(requestMap.get("deptId")));
		}

		log.setDataAuth(StrKit.toString(requestMap.get("dataAuth")));
		log.setCreateTime(DateKit.currentTime());
		log.setIp(ip);
		log.setPort(new BigDecimal(port));
		log.setReqdata(requestInfo);
		log.setUrl(url);
		log.setResdata(responseInfo);

		ServiceFacade.getDaoSupport().insert(log);
	}
	
	/**
	 * 获取通过多语言翻译后的字符串
	 * 
	 * @param msg
	 * @return
	 */
	public static String getMulLaguageString(String msg) {
		return getMulLaguageString( msg,"zh_CN" , "default_module");
	}
	
	/**
	 * 获取通过多语言翻译后的字符串
	 * 
	 * @param msg
	 * @return
	 */
	public static String getMulLaguageString(String msg,String languageType) {
		return getMulLaguageString( msg,languageType , "default_module");
	}
	

	/**
	 * 获取通过多语言翻译后的字符串
	 * 
	 * @param msg
	 * @return
	 */
	public static String getMulLaguageString(String msg,String languageType,String module) {
		StringBuffer sb=new StringBuffer();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		sb.append("select t.language_en_name from ms_language_type t WHERE t.language_code=:TYPE");
		params.put("TYPE", languageType);
		List<Map<String, Object>> list  = daoSupport.queryForMapList(sb.toString(), params);
		if (list == null || list.size() ==0) {
			return msg;
		}
		list = daoSupport.convertMapKey(list, MapKeyCaseType.LOWER);
		
		StringBuffer sb2=new StringBuffer();
		Map<String, String> params2 = new HashMap<String, String>(16);
		String value= list.get(0).get("language_en_name").toString().toLowerCase();
		sb2.append(" select t." + value + " from ms_language t WHERE t.msgname =:MSG ");
		sb2.append(" and module_code=:MODULE");
		params2.put("MSG", msg);
		params2.put("MODULE", module);
		List<Map<String, Object>> list2  = daoSupport.queryForMapList(sb2.toString(), params2);
		if (list2 == null || list2.size() ==0) {
			return msg;
		}
		list2 = daoSupport.convertMapKey(list2, MapKeyCaseType.LOWER);
		return list2.get(0).get(value).toString() == null ? msg : list2.get(0).get(value).toString();
	}
	
	/**
	 * sqlStr.append(
				" SELECT\n" + 
				"T.TEST_STEP,--检验阶别\n" + 
				"T2.VALUE AS TEST_STEP_NAME,--检验阶别名称\n" + 
				"T.TEST_ITEM_TYPE,--项目类型\n" + 
				"T3.VALUE AS TEST_ITEM_TYPE_NAME,--项目类型名称\n" + 
				"T.TEST_ITEM_SN,--项目代码\n" + 
				"T.TEST_ITEM_NAME,--项目名称\n" + 
				"T.TEST_WAY,--检验方法\n" + 
				"T4.VALUE AS WAY , --检验方法名称\n" + 
				"T.TEST_CONTENT, --检验内容\n"+
				"T.MIN_VALUE,--最小值\n" + 
				"T.MAX_VALUE,--最大值\n" + 
				"T.TEST_RANGE,T.UPLOADFILE_FLAG \n"+
				"FROM T_QM_TEST_ITEM T\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T.TEST_STEP = T2.CODE 	AND T2.DICT_CODE = 'TEST_STEP'\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='TEST_ITEM_TYPE' AND T.TEST_ITEM_TYPE = T3.CODE\n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='TEST_WAY' AND T.TEST_WAY = T4.CODE\n" +
				"WHERE T.DATA_AUTH=:DATA_AUTH AND T.TEST_STEP=:TEST_STEP ");
		params.put("DATA_AUTH", dataAuth);
		params.put("TEST_STEP", testStep);
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	 * @param map
	 * @param publicPath
	 * @param photoPath
	 * @param list
	 * @param context
	 * @return
	 */

	public static Map<String, Object> saveFileUrl(Map<String, Object> map, String publicPath, String photoPath,
			List<String> list, IHttpServiceContext context) {
		Map<String, Object> maps = new HashMap<String, Object>();
		List<String> pathList = new ArrayList<String>();
		Boolean res = true;
		StringBuffer message = new StringBuffer();
		FileWriter fw = null;
		try {

			if (StrKit.isNotBlank(map.get("LABELCSS"))) {
				String filePath = "";// "/appdata/mc-cloud-orcl/dev/mc-buss/storage";
				if (StrKit.isBlank(filePath)) {
					filePath = System.getProperty("catalina.home") + "/" + "storage";
				}
				String path = filePath + publicPath + photoPath;
				File newFile = new File(path);
				if (!newFile.exists()) {
					newFile.mkdirs();
				}
				// http://localhost:8080/N3/buss/bussModel.ms?exeid=57d003d569cb47ce82a8b2331b4d54cb&FUNC_CODE=F_bef70d8ad5784adeb913988e1c23741c&FUNC_ID=ba0d6c7eb1f34ab09c386b1291622287&path=adedabd6ad45447ea32589f446bdbe36
//	            JSONArray json = JSONArray.fromObject(map.get("LABELCSS"));
				JSONArray json = new JSONArray(map.get("LABELCSS").toString());
				for (int i = 0; i < list.size(); i++) {
					String fileTxt = list.get(i);
					
					String imgName = StrKit.uuid() + ".txt";

					File file = new File(path + "/" + imgName);
					if (!file.exists()) {
						file.createNewFile();
					}
					OutputStream outputStream1 = new FileOutputStream(path + "/" + imgName);
					// BufferedWriter
					try {
						outputStream1.write(fileTxt.getBytes());
					} catch (Exception e) {
						// TODO: handle exception
					} finally {
						outputStream1.close();
					}
					String contextPath = context.getRequest().getContextPath();
					// 从项目名称开始的url:N2/fp/FpAction_mainFrameFp.ms
					String requestURI = context.getRequest().getRequestURI();
					String url[] = requestURI.split("/");
					// url路径
					StringBuffer urlPath = context.getRequest().getRequestURL();
					// 获取url路径:http://localhost:8088
//		    		String nowUrl= urlPath.toString().replace(requestURI,"")+"/"+url[1]
//		    				+MCConstants.CONVERT_HTML_PATH;

					PDAPrint pdaPrint = PDAPrint.getInstance();
					JSONArray jsons = new JSONArray(json.get(i).toString());
					for (int j = 0; j < jsons.length(); j++) {
						String img = StrKit.uuid() + ".jpg";
						try (OutputStream outputStream = new FileOutputStream(path + "/" + img)) {
							
							String jsonString = jsons.get(j).toString();// .replaceAll("\\", "");
//							System.out.println("jsonString="+jsonString);
							logger.error("传给jar包的数据,第"+j+"条:" + jsonString);
							BufferedImage image = pdaPrint.draw(jsonString);
							ImageIO.write(image, "jpg", outputStream);
							outputStream.close();
						} catch (Exception e) {
//							res = false;
//							message.append(PDAConstants.optError + e);
							logger.error("draw图片异常", e);
//							e.printStackTrace();
							maps.put("falseMsg", "draw图片异常:" + e.getMessage());
						}
						InputStream inputStream = new FileInputStream(path + "/" + img);
						// 保存文件
						String img1 = StrKit.uuid() + ".jpg";
						String realPath = ServiceFacade.getStorageService()
								.uploadPublicFile(FilePathKit.join(photoPath, img1), inputStream, false);
						inputStream.close();
						String accessUrl = ServiceFacade.getStorageService().getOpenFileUrl(realPath);
						pathList.add(accessUrl);
					}
					
//		            PDAPrint pdaPrint = new PDAPrint(nowUrl+imgName,json.get(i).toString());
				
				}
			}
		} catch (Exception e) {
			logger.error("保存图片异常", e);
			maps.put("falseMsg", "保存图片异常:" + e.getMessage());
		} finally {
			try {
				if (null != fw) {
					fw.close();
				}

			} catch (Exception e) {
//				e.printStackTrace();
			}

		}
		maps.put("fileList", pathList);
		maps.put("res", res);
		maps.put("message", message);
		return maps;
	}

	/**
	 * @Description:获取httpurl
	 * @Return:nowUrl -获取httpurl
	 * @Author: wzy
	 * @ChangeLog: 2020-2-25 wzy 创建方法
	 */
	public static String getUrl(IHttpServiceContext context) {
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
	 * @Description:根据编码查询数据字典的数据
	 * @Param: dictCode 数据字典编码
	 * @Return: poList 数据字典数据
	 * @Author: wzy
	 * @ChangeLog: 2020-3-5 wzy 创建方法
	 */
	public static List getDictVal(String dictCode, Object code) {

		return getDictVal(dictCode, new Object[] { code });
	}

	/**
	 * @Description:根据编码查询数据字典的数据
	 * @Param: dictCode 数据字典编码
	 * @Return: poList 数据字典数据
	 * @Author: wzy
	 * @ChangeLog: 2020-3-5 wzy 创建方法
	 */
	public static List getDictVal(String dictCode, Object code[]) {

		String dictValSql = "SELECT T.CODE,T.VALUE VAL FROM SY_DICT_VAL T WHERE T.DICT_CODE=:dictCode ";
		List<Map<String, Object>> poList;
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("dictCode", dictCode);
		if (null != code && code.length > 0) {
			if (code.length > 1) {
				dictValSql += " AND CODE IN ('" + StrKit.join("','", code) + "') ORDER BY T.DISP_INDX ";
			} else {
				if (StrKit.isBlank((String) code[0])) {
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
	 * 返回接口请求参数的字符串
	 * 
	 * @param enumString
	 * @return
	 */
	public static String paramsString(HttpServletRequest request, Logger logging) {
		Enumeration<String> enumString = request.getParameterNames();
		StringBuffer sb = new StringBuffer();
		while (enumString.hasMoreElements()) {
			String key = (String) enumString.nextElement();
			sb.append(key);
			sb.append("=");
			sb.append(request.getParameter(key));
			sb.append("&");
//			logging.error("key=="+key+",v="+request.getParameter(key));
		}
		return sb.toString();
	}

	/**
	 * 返回接口请求参数的字符串
	 * 
	 * @param enumString
	 * @return
	 */
	public static String paramsString(HttpServletRequest request) {
		Enumeration<String> enumString = request.getParameterNames();
		StringBuffer sb = new StringBuffer();
		while (enumString.hasMoreElements()) {
			String key = (String) enumString.nextElement();
			sb.append(key);
			sb.append("=");
			sb.append(request.getParameter(key));
			sb.append("&");
		}
		return sb.toString();
	}

	/**
	 * 获取货架亮灯对象
	 * 
	 * @return
	 */
	public static Shelfexecutor getShelfexecutor() {
		String shelfType = ServiceFacade.getAppParamService().getStringValue("SHELF_TYPE", Scope.PRODUCT,
				"default_module");
		String shelfUrl = ServiceFacade.getAppParamService().getStringValue("SHELF_URL", Scope.PRODUCT,
				"default_module");
		Shelfexecutor shelfexecutor = new Shelfexecutor(shelfType, shelfUrl);
		return shelfexecutor;
	}
}