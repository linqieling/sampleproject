package com.more.mes.common.utils.cloud;

import java.io.File;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.http.MultipartFile;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.util.http.CloudUtil;
import com.more.mes.util.http.HttpUtil;
import com.more.fw.common.tools.IdKit;

/**
 * @Title 标签同步模板类
 * @Description 验证登录url、账号、密码是否正确，单个模板同步，模板同步（标签模板使用）
 * @ClassName CloudTemplateSync
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 * 
 */
public class CloudTemplateSync {
	private static final Log log = LogFactory.getLog(CloudTemplateSync.class);
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();
	/**
	 * 验证云登录的地址账号密码是否有效,无效时返回对应的错误信息
	 * @return
	 * @Author yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建类
	 */
	public static Map<String, String> cloudLogin(String dataAuth, String URL, String LOGINNAME, String PWD) {
		CloudUtil cloudUtil = new CloudUtil(dataAuth);
		Map<String, String> result = new HashMap<String, String>();
		String url = URL + cloudUtil.LOGINURL_ORI;
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("username", LOGINNAME);
		map.put("password", PWD);
		map.put("languagecode", CloudUtil.zh_CN);
		String map2json = HttpUtil.map2json(map);
		List<String> lists = HttpUtil.exec("", url, map2json);
		if (StringUtils.isNotBlank(lists.get(0))) {
			JSONObject jsonLoginObject = new JSONObject(lists.get(0));
			if (jsonLoginObject.get("LoginResult") != null
					&& jsonLoginObject.get("LoginResult").toString().equals("1")) {
				result.put("res", "OK");
				result.put("msg", "OK");
//        CloudUtil.URL="";
//        cloudUtil.LOGINNAME="";
//        cloudUtil.PWD="";
			} else {
				result.put("res", "NG");
				result.put("msg", "账号密码登陆失败");
			}
		} else {
			result.put("res", "NG");
			result.put("msg", "接口没有返回信息");
		}
		return result;
	}
	
	 /**
     * 全部同步
     * 同步云标签模板信息
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static Map<String,Object> syncCloudTemplateAll(String dataAuth) {
        CloudUtil cloudUtil= new CloudUtil(dataAuth);
        Map<String,Object> result=new HashMap<String,Object>();
        
        String url=cloudUtil.getURL()+cloudUtil.LABELINFOURL+"&FALG=getId&LOGIN_NAME="+cloudUtil.getLoingName()+"&PWD="+cloudUtil.getPWD();
        System.out.println(url);
        List<String> results = HttpUtil.exec("", url, "");
        
        //{"RES":"OK","temDataLs":[{"ID":"1b691f9274c547a6af7bdb3f05d7d0ff","EDIT_TIME":"2018-05-17 09:53:15"}]
        try {
            JSONObject jsonObject = new JSONObject(results.get(0));
            if(((Map<String, String>) jsonObject).containsKey("RES")&&jsonObject.get("RES").toString().equals("OK")) {
                List<Map<String, Object>> temData = (List<Map<String, Object>>)jsonObject.get("temDataLs");
                int size=temData.size();
                for(int i=0;i<size;i++) {
                    Map<String, Object> temp=temData.get(i);
//                    if(!temp.get("ID").toString().equals("458ec75a33e744f79ad2e6d74608ae60")) {
//                        continue;
//                    }
                    String TEMID=temp.get("ID").toString();
                    //判断是否需要同步云标签
                    if(chkIsSyncTemplate(TEMID)) {
                        url=cloudUtil.getURL()+cloudUtil.LABELINFOURL+"&TEMID="+TEMID+"&LOGIN_NAME="+cloudUtil.getLoingName()+"&PWD="+cloudUtil.getPWD();
                        List<String> resultItems = HttpUtil.exec("", url, "");//获取单个标签模板的数据
                        JSONObject jsonObjectItem = new JSONObject(resultItems.get(0));
                        if(((Map<String, String>) jsonObjectItem).containsKey("RES")&&jsonObjectItem.get("RES").toString().equals("OK")) {
                            result=syncCloudTemplateById(jsonObjectItem,dataAuth,"0");
                        }else {
                            result.put("res", "NG");
                            result.put("msg", "云标签接口获取同步数据项出错");
                        }
                    }
                }
            }else {
                result.put("res", "NG");
                result.put("msg", "云标签接口返回报文出错");
                log.error(results.get(0));
            }
        }catch(Exception e) {
            result.put("res", "NG");
            result.put("msg", "云标签接口异常" + e.getMessage());
            log.error(e);
            return result;
        }
        
        return result;
    }
    
    /**
     * 
     * 判断云标签模板是否需要同步
     *
     * @param temID
     * @return boolean true 要同步，false不需要
     */
    @SuppressWarnings("unchecked")
    private static boolean chkIsSyncTemplate(String TEMID) {
        boolean result=true;
        String sql="SELECT sync_flag FROM t_co_label_template T WHERE T.ID=? ";
        List<Map<String,Object>> lists = daoSupport.queryForMapList(sql, new Object[] {TEMID});
        if(lists.size()>0&&lists.get(0).get("sync_flag").toString().equals("0")) {
            result=false;
        }
        return result;
    }
    
    /**
     * 
              * 解析单个标签模板的数据，并保存
     *
     * @param jsonObjectItem 模板JSON
     * @param DATA_AUTH 组织机构
     * @param ISOffLine  是否离线导入 1是，0否
     * @return Map<String,String> 返回处理结果
     * @throws Exception 
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Map<String,Object> syncCloudTemplateById(JSONObject jsonObjectItem,String DATA_AUTH,String ISOffLine) throws Exception{
        CloudUtil cloudUtil= new CloudUtil(DATA_AUTH);
        Map<String,Object> result =new HashMap<String,Object>();
        //MsHTranMan tran = BussService.getHbTran();
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
            String cloudProjectPath=cloudUtil.getURL();//云标签的 地址
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
           
            List<Map<String, Object>> temLs = (List<Map<String, Object>>)jsonObjectItem.get("temLs");
            if(temLs.size()>0) {
            	String delIds = "";
                for(int i=0;i<temLs.size();i++) {
                    String templateID=temLs.get(i).get("ID").toString();
                    delIds += "'"+temLs.get(i).get("ID") + "',";
                }
                //删除当前标签信息
                Integer num = delTemInfo(delIds.substring(0,delIds.lastIndexOf(",")));
                if(num != 1) {
                	throw new Exception("删除当前标签信息失败");
                }
            }else {
            	throw new Exception("标签模板报文信息不正确");
            }
            List<Map<String, Object>> dataItemLs = (List<Map<String, Object>>)jsonObjectItem.get("dataItemLs");
            List<Map<String, Object>> mprLs = (List<Map<String, Object>>)jsonObjectItem.get("mprLs");
            //添加标签模板信息
            for (int j = 0; j < temLs.size(); j++ ) {
                Map<String, Object> temLsMap = temLs.get(j);
                String templateID = temLsMap.get("ID").toString();
                for (Object key : temLsMap.keySet()) {
                    if ("null".equals(temLsMap.get(key).toString())) {
                        temLsMap.put((String)key, "");
                    }
                }
                LabelTemplate labelTemplate = new LabelTemplate();
                labelTemplate.setDataAuth(DATA_AUTH);
                labelTemplate.setLabelcss(temLsMap.get("LABELCSS") + "");
                labelTemplate.setCreateTime(sdf.parse(temLsMap.get("CREATE_TIME").toString()));
                labelTemplate.setEditTime(sdf.parse(temLsMap.get("EDIT_TIME").toString()));
                if (StringUtils.isNotBlank(temLsMap.get("LABEL_LENGTH") + "")) {
                    labelTemplate.setLabelLength(new BigDecimal(temLsMap.get("LABEL_LENGTH").toString()));
                }
                if (StringUtils.isNotBlank(temLsMap.get("LABEL_WIDTH") + "")) {
                    labelTemplate.setLabelWidth(new BigDecimal(temLsMap.get("LABEL_WIDTH").toString()));
                }
                labelTemplate.setSyncTime(new Date());
                labelTemplate.setDocFlag("N");
                if(StringUtils.isBlank(temLsMap.get("ID") + "")) {
                	labelTemplate.setId(IdKit.fastSimpleUUID());
                }else {
                	labelTemplate.setId(temLsMap.get("ID") + "");
                }

                if(StringUtils.isNotBlank(temLsMap.get("create_user") + "")) {
                	labelTemplate.setCreateUser(temLsMap.get("create_user") + "");
                }
                if(StringUtils.isNotBlank(temLsMap.get("edit_user") + "")) {
                	labelTemplate.setEditUser(temLsMap.get("edit_user") + "");
                }
                
                //样例图（路径）不为空
                if (StringUtils.isNotBlank(temLsMap.get("SAMPLE_MAP") + "")) {
                    //非离线导入
                    if(ISOffLine.equals("0")) {
                      //下载图片 保存图片路径
                     //   String savePath=Constants.getWEB_ROOT_PATH()+CloudUtil.DATAITEMPIC_PATH_FW+templateID+"/";//下载图片 保存图片路径
                    	String savePath="/home/pro/n2_3.0/file_storage/dev/fs/public"+CloudUtil.DATAITEMPIC_PATH_FW+templateID+"/";
                    
                    	FileUtil.createDir(savePath);//创建目录
                        //SAMPLE_MAP=res/updoc/buss/ei/morelabel/template/img/a3eab932a27b49a78c15e77e5218cb8d.png
                        String fileName=temLsMap.get("SAMPLE_MAP").toString().substring(temLsMap.get("SAMPLE_MAP").toString().lastIndexOf("/") + 1);//图片的名字
                        String httpurl=cloudProjectPath+"/"+temLsMap.get("SAMPLE_MAP").toString();
                        labelTemplate.setSampleMap("/res"+CloudUtil.DATAITEMPIC_PATH_FW+templateID+"/"+fileName);
                        
                        String downRes=FileUtil.download(httpurl, fileName, savePath);
                        if("NG".equals(downRes)) {
                        	throw new Exception("同步样例图出错");
                        }
                    }
                }
                daoSupport.insert(labelTemplate);
               // break; //实际只有一条 数据
            }
            //添加数据项信息 ML_DATA_ITEMS
            for (int j = 0; j < dataItemLs.size(); j++ ) {
                Map<String, Object> temItemMap = dataItemLs.get(j);
                String templateID = temItemMap.get("TEMPLATE_ID").toString();
                for (Object key : temItemMap.keySet()) {
                    if ("null".equals(temItemMap.get(key).toString())) {
                        temItemMap.put((String)key, "");
                    }
                }
                LabelDataItems labelDataItems = new LabelDataItems();
                labelDataItems.setDataAuth(DATA_AUTH);
                labelDataItems.setCreateTime(sdf.parse(temItemMap.get("CREATE_TIME").toString()));
                if(StringUtils.isBlank(temItemMap.get("ID") + "")) {
                	labelDataItems.setId(IdKit.fastSimpleUUID());
                }else {
                	labelDataItems.setId(temItemMap.get("ID") + "");
                }
                if(StringUtils.isNotBlank(temItemMap.get("create_user") + "")) {
                	labelDataItems.setCreateUser(temItemMap.get("create_user") + "");
                }
                if(StringUtils.isNotBlank(temItemMap.get("edit_user") + "")) {
                	labelDataItems.setEditUser(temItemMap.get("edit_user") + "");
                }
                labelDataItems.setEditTime(sdf.parse(temItemMap.get("EDIT_TIME").toString()));
                daoSupport.insert(labelDataItems);

                if ("Y".equals(temItemMap.get("PICTURE_FLAG"))&& StringUtils.isNotBlank(temItemMap.get("PICTURE_PATH") + "")) {
                    //非离线导入
                    if(ISOffLine.equals("0")) {
                        String savePath = propertiesParamService.getProperty("WEB_ROOT_PATH") +CloudUtil.DATAITEMPIC_PATH_FW+templateID+"/";//下载图片 保存图片路径
                        //FileHelper.createDir(savePath);//创建目录
                        //PICTURE_FLAG=2ff07443e91c460da6911d4987a4a5f3.png
                        String fileName=temItemMap.get("PICTURE_PATH").toString();//图片的名字
                        String httpurl=cloudProjectPath+CloudUtil.DATAITEMPIC_PATH_FW+temItemMap.get("PICTURE_PATH").toString();
                        String downRes=FileUtil.download(httpurl, fileName, savePath);
                        if("NG".equals(downRes)) {
                        	throw new Exception("同步数据项图出错");
                        }
                    }
                }
            }
            // 包装规则
//            for (int j = 0; j < mprLs.size(); j++ ) {
//                Map<String, Object> packRuleMap = mprLs.get(j);
//                for (Object key : packRuleMap.keySet()) {
//                    if ("null".equals(packRuleMap.get(key).toString())) {
//                        packRuleMap.put((String)key, "");
//                    }
//                }
//                TableDataMapExt dataMapExt = new TableDataMapExt();
//                dataMapExt.setTableName("ML_PACKAGING_RULES");
//                Map dataMap = dataMapExt.getColMap();
//                dataMap.putAll(packRuleMap);
//                dataMap.put("DATA_AUTH", DATA_AUTH);
//                dataMap.put("CREATE_TIME",sdf.parse(packRuleMap.get("CREATE_TIME").toString()));
//                dataMap.put("EDIT_TIME",sdf.parse(packRuleMap.get("EDIT_TIME").toString()));
//                CommMethod.getBaseService().save(dataMapExt);
//            }
            transactionManager.commit(transactionStatus);
        }catch(Exception e) {
            e.printStackTrace();
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
            result.put("res", "NG");
            result.put("msg", "同步失败" + e.getMessage());
            return result;
        }
        
        result.put("res", "OK");
        result.put("msg", "同步成功");
        return result;
    }
    
    /**
     * 
     * 根据标签模板ID 删除标签的信息(标签模板、标签模板明细、包装规则和图片信息)
     *
     * @param TEMID 标签模板ID
     */
    @SuppressWarnings("unchecked")
    private static int delTemInfo(String TEMID) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
            String sql="SELECT SAMPLE_MAP FROM t_co_label_template T WHERE T.ID in ("+TEMID+") ";
            List<Map<String,Object>> listTemplate = daoSupport.queryForMapList(sql);
            if(listTemplate.size()>0) {
              //删除 样例图（路径）
                if(StringUtils.isNotBlank(listTemplate.get(0).get("SAMPLE_MAP") + "")) {
                    FileUtil.deleteFile(propertiesParamService.getProperty("WEB_ROOT_PATH") + listTemplate.get(0).get("SAMPLE_MAP"));
                }
            }
            
            //删除模板信息
            sql="delete from t_co_label_template T WHERE ID in ("+TEMID+")";
            daoSupport.executeSQL(sql);
            //删除标签模板数据项图  如果存在则删除
            sql="SELECT PICTURE_FLAG,PICTURE_PATH FROM T_CO_LABEL_DATA_ITEMS T WHERE T.TEMPLATE_ID in ("+TEMID+") ";
            List<Map<String,Object>> lists = daoSupport.queryForMapList(sql);
            int size = lists.size();
            for(int i = 0;i < size;i++) {
                Map<String,Object> temp=lists.get(i);
                
                if(StringUtils.isNotBlank(temp.get("PICTURE_FLAG") + "")) {
                    if ("Y".equals(temp.get("PICTURE_FLAG"))&& StringUtils.isNotBlank(temp.get("PICTURE_PATH") + "")) {
                        FileUtil.deleteFile(propertiesParamService.getProperty("WEB_ROOT_PATH") + CloudUtil.DATAITEMPIC_PATH_FW+temp.get("PICTURE_PATH"));
                    }
                    
                }
            }
            //删除数据项信息 ML_DATA_ITEMS
            sql="DELETE FROM ML_DATA_ITEMS T WHERE T.TEMPLATE_ID in ("+TEMID+") ";
            daoSupport.executeSQL(sql);
            // 删除包装规则 ML_PACKAGING_RULES
            sql="DELETE FROM ML_PACKAGING_RULES WHERE ITEM_LABEL_ID in ("+TEMID+")";
            daoSupport.executeSQL(sql);
            transactionManager.commit(transactionStatus);
            return 1;
		} catch (Exception e) {
			log.error(e);
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			return 0;
		}
    }
    
    /**
     * 
     * 单个模板的重新同步
     *
     * @param TemplateID 模板ID
     * @param DATA_AUTH 组织机构
     * @return
     */
    public static Map<String,Object> ReSyncTemplateById(String TemplateID,String DATA_AUTH){
        CloudUtil cloudUtil= new CloudUtil(DATA_AUTH);
        Map<String,Object> result =new HashMap<String,Object>();
        try {
            String url=cloudUtil.getURL()+ cloudUtil.LABELINFOURL+"&TEMID="+TemplateID+"&LOGIN_NAME="+cloudUtil.getLoingName()+"&PWD="+cloudUtil.getPWD();
            List<String> resultItems = HttpUtil.exec("", url, "");//获取单个标签模板的数据
            JSONObject jsonObjectItem = new JSONObject(resultItems.get(0));
            if(((Map<String, String>) jsonObjectItem).containsKey("RES")&&jsonObjectItem.get("RES").toString().equals("OK")) {
                result=syncCloudTemplateById(jsonObjectItem,DATA_AUTH,"0");
            }else {
                result.put("res", "NG");
                result.put("msg", "云标签接口获取同步数据项出错");
            }
        }catch(Exception e) {
            e.printStackTrace();
            result.put("res", "NG");
            result.put("msg", "处理出错");
        }
        
        return result;
    }
    
    /**
     * 
     * 云标签模板离线同步
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static Map<String,Object> syncCloudTemplateByOffLine(MultipartFile file,String fileName,String DATA_AUTH){
        Map<String,Object> result =new HashMap<String,Object>();
        try {
            String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);
            if(!"zip".equals(extensionName.toLowerCase())) {
                result.put("res", "NG");
                result.put("msg", "请选择正确的.zip文件");
                return result;
            }
            String filePath = propertiesParamService.getProperty("app.storage.path") + CloudUtil.CLOUD_OFFLINE_DIR_TEMP; 
            FileUtil.writeUpMultipartFileToFile(filePath, fileName, file);//zip文件保存到临时目录
            String realName= fileName.substring(0,fileName.lastIndexOf("."));//解压后的文件夹名
            //File newFile=new File(filePath+file.getName());
            //FileHelper.unZipFiles(filePath+file.getName(),filePath + realName);
            //TODO 此处缺少解压文件类
            //CompressUtils.unzip(filePath+fileName, filePath );//解压文件
            
            File resFile = new File(filePath + realName + "/interil.txt");
            if(resFile.exists()) {
                String content=FileUtil.readFileContent(resFile);
                if(StringUtils.isNotBlank(content)) {
                    JSONObject jsonObject = new JSONObject(java.net.URLDecoder.decode(java.net.URLDecoder.decode(content, "UTF-8"), "UTF-8"));
                    result=syncCloudTemplateById(jsonObject,DATA_AUTH,"1");
                    
                    List<Map<String, Object>> temLs = (List<Map<String, Object>>)jsonObject.get("temLs");
                    if(temLs.size()==0) {
                        result.put("res", "NG");
                        result.put("msg", "上传的zip包interil.txt内容为空,上传失败!");
                    }else {
                        for(int i=0;i<temLs.size();i++) {
                            String templateID=temLs.get(i).get("ID").toString();
                            FileUtil.copyDir(filePath + realName, propertiesParamService.getProperty("app.storage.path") + CloudUtil.DATAITEMPIC_PATH_FW+templateID);
                        }
                    }
                }else {
                    result.put("res", "NG");
                    result.put("msg", "上传的zip包interil.txt内容出错,上传失败!");
                }
            }else {
                result.put("res", "NG");
                result.put("msg", "上传的zip包interil.txt文件不存在,上传失败!");
            }
            
            try {
              //删除临时文件
                FileUtil.deleteFile(filePath+fileName);//删除压缩包
                FileUtil.deleteDirectory(filePath + realName);//删除文件夹
            }catch(Exception e) {
                
            }
            
        }catch(Exception e) {
            e.printStackTrace();
            result.put("res", "NG");
            result.put("msg", "处理出错");
        }
        return result;
    }
}
