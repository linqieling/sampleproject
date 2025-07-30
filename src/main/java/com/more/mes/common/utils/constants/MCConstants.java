package com.more.mes.common.utils.constants;


import com.more.fw.api.enums.Scope;
import com.more.mes.common.utils.AppParamUtil;

/**
 * @Title MC常量类
 * @Description MC常量类
 * @ClassName MCConstants
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-5-11 yuqian 创建类 
 * 
 */

public class MCConstants {
	
	/**
	 * 平台上传默认路径 不要修改此路径，此路径为平台固定
	 */
	public static final String BUSS_COMP = fixPath("/buss/comp");
	
	/**
	 * execl导出文件临时保存路径
	 */
	public static final String EXPORT_FILE_PATH = fixPath("up_load/excel/");

	// 本机MAC地址静态变量 不要加final 不然会导致类报错
		public static String SERVER_MAC = "";  
		 
 

		// 标签模板信息服务器保存文件的相对路径
		public static final String TAGTEMPLATE_PATH = fixPath("/base/tagtemplate/");

		// 标签模板信息服务器保存图片的相对路径
		public static final String TAGTEMPLATEPTHOTO_PATH = fixPath("/base/tagtemplate/photo/");

		// 标签模板信息服务器临时存储文件的相对路径
		public static final String TEMPLATE_ZIP_TEMPORARY_PATH = fixPath("/base/tagtemplate/temporary/");
 
		//图片资源默认上传路径
		public static final String RES_PHOTO_PATH = fixPath("/base/res/photo/");
		
		// 摩尔打印认证名称
		public static final String PRINTER_LIC_NAME = "lic.jsp";
	
		
		public static final String COMM_UPLOAD_FILES_ATTR_KEY = "_COMM_UPLOAD_FILES_ATTR_KEY";
		
		//同步应用所在路径
		public static String APP_PATH = AppParamUtil.getStringValue("N2_TPM_PATH", Scope.PRODUCT, "default_module", "");
		
		//通用接口配置缓存集
		public static final String PRO_COMM_INTERFACE_CONFIG = "pro_comm_interface_config";
		//通用接口配置缓存集 IF_CONFIG_MAP
		public static final String IF_CONFIG_MAP = "if_config_map";
		//通用接口配置缓存集 IF_CONFIG_AUTH_LIST
		public static final String IF_CONFIG_AUTH_LIST = "if_config_auth_list";
		

		//条码生成缓存集 PRO_SN_SERVICE_CACHE
		public static final String PRO_SN_SERVICE_CACHE = "pro_sn_serice_cache";
		//条码生成缓存集 SN_DATE_STR1
		public static final String SN_DATE_STR1 = "sn_date_str1";
		//条码生成缓存集 SN_DATE_STR2
		public static final String SN_DATE_STR2 = "sn_date_str2";
		//条码生成缓存集 SN_SERIAL_NUM1
		public static final String SN_SERIAL_NUM1 = "sn_serial_num1";
		//条码生成缓存集 SN_SERIAL_NUM2
		public static final String SN_SERIAL_NUM2 = "sn_serial_num2";
		
		//24/09/20 cqf 添加 ===================================
		/**
		 * 接口返回信息提示
		 */
		public static final String ERP_RETURN_MSG_ONE = "更新成功";
		public static final String ERP_RETURN_MSG_TWO = "部分更新成功";
		public static final String ERP_RETURN_MSG_THREE = "更新失败";
		
		/****************************************************************
		 ********** 供应链相关系统配置 begin ****************
		 ****************************************************************/

		// 对scm数据同步所用组织机构
		public static String SCM_DATA_AUTH = "1";

		// 对scm数据同步所用appId
		public static String SCM_APPID = "30f7650d11824cda8b7ae135866651c2";

		// 对scm数据同步所用appkey
		public static String SCM_APPKEY = "e1b6c7af447344bd922c00878002efed";

		// N2需要同步供应商的组织机构
		public static String N2_DATA_AUTH = "FA174AFF136D496A87B65443D22357E3";

		// 对scm数据同步所用组织机构
		public static String SCM_ENTERPRISE_CODE = "A100063";

		// 对scm标签图片路径
		public static String SCM_LAB_IMG = "http://190.160.2.123/wisprint/db/images/";

		/****************************************************************
		 ********** 供应链相关系统配置 end ****************
		 ****************************************************************/
		
		/****************************************************************
		 ********** 系统定义存储文件相对路径 begin ****************
		 * 绝对路径前缀默认为tomcat主目录下storage\fs\public\buss\comp 若cluster.properties
		 * LOCAL_STORAGE_DIR或NFS_DIR有配置，则以配置的为准
		 ****************************************************************/
		// esop服务器保存文件的相对路径
		public static final String ESOP_PATH = fixPath("/tech/esop/");

		// ecn服务器保存文件的相对路径
		public static final String ECN_PATH = fixPath("/tech/ecn/");

		// 工序信息新增照片存储保存文件的相对路径
		public static final String PROCESSINFO_PATH = fixPath("/tech/process/"); 
		
		// MRB服务器保存文件的相对路径
		public static final String MRB_PATH = fixPath("/qm/mrb/");

		// MRB改善报告服务器保存文件的相对路径
		public static final String MRB_CAR_FILE_PATH = fixPath("/qm/mrb_car/");

		// 免检配置服务器保存文件的相对路径
		public static final String EXEMPTIONSEVICE_PATH = fixPath("/qm/exemption/");

		// 客户信息服务器保存文件的相对路径
		public static final String CUSTOMER_PATH = fixPath("/base/customer/");
		
		// 应用更新服务器保存文件的相对路径
		public static final String APPUPDATE_PATH = fixPath("/system/appupdate/");

		// APP导航菜单的图片存储的相对路径
		public static final String APPMENU_PATH = fixPath("/base/appmenu/");

		// 语音文件相对路径
		public static final String VOICE_FILE = fixPath("/system/voice_hint/");

		// 产品更新日志服务器保存文件的相对路径
		public static final String PRODUCTUPDATELOG_PATH = fixPath("/system/updatelog/");

		// 参数配置-系统功能-图片
		public static final String FUNC_PHOTO_PATH = fixPath("/base/func_config/");

		// 设备图片路径
		public static final String DEVICE_PHOTO_PATH = fixPath("/device/baseinfo");

		/****************************************************************
		 ********** 系统定义存储文件相对路径 end ****************
		 ****************************************************************/
		
		//pda打印驱动url
	    public static final String CHROME_DRIVER_PATH = "D:/chromedriver.exe";
	    //wisapp对接，文件转换html 
	    public static final String CONVERT_HTML_PATH = "/buss/bussModel.ms?exeid=57d003d569cb47ce82a8b2331b4d54cb"
				+ "&FUNC_CODE=F_bef70d8ad5784adeb913988e1c23741c"
				+ "&FUNC_ID=ba0d6c7eb1f34ab09c386b1291622287&path=";
	    
		
		
	// 路径替换
	public static String fixPath(String path) {
		return path;
	}
}
