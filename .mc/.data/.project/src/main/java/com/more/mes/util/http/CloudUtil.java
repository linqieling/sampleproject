package com.more.mes.util.http;

import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: CloudUtil
 * @Description: 云标签常量类，云标签接口账号、密码、地址和接口地址
 * @author wangxiang
 * @date 2022-10-19 05:15:06
 */
public class CloudUtil {

    private String LOGINNAME;
    private String PWD;
    private String dataAuth;
    private String URL;
    public static final String zh_CN="zh_CN";
    
    public CloudUtil(String dataAuth) {
        this.dataAuth=dataAuth;
        this.setURL();
        this.setLOGINNAME();
        this.setPWD();
    }
    
    
    /**
     * 
     * 获取参数配置信息（不区分组织机构）
     *
     * @param param
     * @return
     */
    public String getParamValue(String param) {
        String result="";
        if(StrKit.isNotBlank(param)) {
            String sql="SELECT T.VR_VALUE FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS=? AND T.VR_VALUE IS NOT NULL AND T.DATA_AUTH= ? ";
            @SuppressWarnings("unchecked")
            List<Map<String,Object>> list= ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] {param,this.dataAuth});
            if(StrKit.isNotBlank(list)&&list.size()>0) {
                result=list.get(0).get("VR_VALUE").toString();
            }
        }
        return result;
    }
    
    
    /**
     * HTTPS 登录URL//https://morelabel.cn:8444/
     */
    public  String LOGINURL="/http/interface.ms?model=label&method=ValidateUser";
    
    /**
     * HTTP 原始的登录地址
     */
    public  String LOGINURL_ORI="/http/interface.ms?model=label&method=ValidateUser";
    
    /**
     * 添加打印标签任务URL
     */
    public   String ADD_LABEL_TASK_URL="/http/interface.ms?model=label&method=AddLabelTask";
    /**
     * 修改打印标签任务URL
     */
    public   String ML_LABEL_TASK_URL="/http/interface.ms?model=label&method=EditLabelTask";
    /**
     * 删除打印标签任务URL
     */
    public   String DEL_LABEL_TASK_URL="/http/interface.ms?model=label&method=DelLabelTask";
    
    /**
     * 电子料标签 打印的信息同步到本地
     */
    public   String DOWNLOAD_LABEL_URL="/http/interface.ms?model=label&method=DownLoadLabel";
    
    /**
     * 云标签模板同步接口URL
     * 
     */
    public  String LABELINFOURL="/http/interface.ms?model=TemplateSynchro&method=TemplateSynchroFunc";
    
    
    /**
     * 上传物料信息接口
     */
    public  String ADD_ITEMINFO_URL="/http/interface.ms?model=label&method=AddItemInfor";
    
    /**
     * 上传供应商信息
     */
    public  String ADD_SUPPLYINFO_URL="/http/interface.ms?model=label&method=AddSupplyInfor";

    
    /**
     * 物料标签  标签ID
     * 云标签id
     */
    public  static final String ITEM_LABELID="458ec75a33e744f79ad2e6d74608ae60";
    
    /**
     * 云标签图片保存路径
     */
   // public static String CLOUD_SAVEIMG_DIR="/buss/reso/product/cloud/";
    /**
             * 离线模板临时保存路径
     */
//    public static final String  CLOUD_OFFLINE_DIR_TEMP="/up_load/comm/dataItemPic/temp/";
    public static final String CLOUD_OFFLINE_DIR_TEMP = "/buss/reso/product/cloud/";
    
    /**
             * 访问云标签数据项图片路径
     */
//    public final static String DATAITEMPIC_PATH_FW = "/up_load/comm/dataItemPic/";
    public final static String DATAITEMPIC_PATH_FW = "/buss/reso/product/";
    
    


    public String getLOGINNAME() {
        return LOGINNAME;
    }

    public void setLOGINNAME() {
        LOGINNAME=getParamValue("G002");
    }

    public void setPWD() {
        PWD=getParamValue("G003");
    }

    public void setURL() {
        URL=getParamValue("G001");
    }
    
    /**
     * 云标签域名地址
     */
    public  String getURL() {
        return URL;
    }
    
    /**
     * 
     * 获取云标签账号
     *
     * @return
     */
    public  String getLoingName() {
        return LOGINNAME;
    }
    /**
     * 
     * 获取云标签密码
     *
     * @return
     */
    public  String getPWD() {
        return PWD;
    }

    
}
