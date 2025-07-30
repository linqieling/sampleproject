package com.more.mes.common.cloud.base;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.fw.common.tools.StrKit;
import com.more.mes.util.http.CloudUtil;
import com.more.mes.util.http.HttpUtil;
import com.more.mes.util.log.BussLogger;
/**
 * 
 * @Title 云标签基类
 * @description 云标签基类 会话属性和登录接口
 * @ClassName CloudBase
 * @author wxw
 * @version 1.0 developer 2020年6月1日 created
 * @see CloudBase
 * @since 2020年6月1日
 * @Copyright: Copyright (c) 2020
 * @Company: morelean
 */

public  class CloudBase  {
 // 初始session为空
    private String sessionId = null;
    
    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    /**
             * 登录标识
     *
     * @return
     */
    public boolean login(String dataAuth) {
        boolean result=false;
        CloudUtil cloudUtil= new CloudUtil(dataAuth);
        String url = cloudUtil.getURL()+ cloudUtil.LOGINURL;
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("username", cloudUtil.getLoingName());
        map.put("password", cloudUtil.getPWD());
        map.put("languagecode", CloudUtil.zh_CN);
        String map2json = HttpUtil.map2json(map);
        List<String> lists = HttpUtil.exec("",url, map2json);
        setSessionId(lists.get(1));
        if(StrKit.isNotBlank(lists.get(0))) {
           // JSONObject jsonLoginObject = JSONObject.fromObject(lists.get(0));
            JSONObject jsonLoginObject = new JSONObject(lists.get(0));
            if (jsonLoginObject.get("LoginResult") != null
                    && jsonLoginObject.get("LoginResult").toString().equals("1")) {
                result=true;
            }
        }else {
            BussLogger.cloudError(this.getClass(),"云标签登录出错,返回报文："+lists.get(0));
        }
        return result;  
    }
    
}
