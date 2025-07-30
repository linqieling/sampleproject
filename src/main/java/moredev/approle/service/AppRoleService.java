package moredev.approle.service;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.approle.dao.AppRoleDao;
import moredev.configinfo.mobilefactory.approle.model.entity.AppRole;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppRoleService {

    private final Log log = LogFactory.getLog(AppRoleService.class);
    //按钮1
    public Map<String,Object> Type1(String roleId, List<Map> list)
    {
        Map<String,Object>resMap=new HashMap<>();
        resMap.put("code","200");
        resMap.put("msg","配置成功");

        list.forEach(x->{
            String type=StrKit.toString(x.get("type"));//类型


            if ("1".equals(type)) {
                Map<String,Object>map=new HashMap();
                Map<String,Object>daoMap=new HashMap<>();
                daoMap.put("tarRoleId",roleId);
                daoMap.put("tarMenuId",StrKit.toString(x.get("id")));
                AppRoleDao.delAppRoleByRole(daoMap);

                map.put("TAS_MENU_ID",StrKit.toString(x.get("id")));
                List<Map<String, Object>> manageList = AppRoleDao.queryShowManage(map);
                saveRole(manageList,roleId);

            } else if ("2".equals(type)) {

                Map<String,Object>map=new HashMap();
                Map<String,Object>daoMap=new HashMap<>();
                daoMap.put("tarRoleId",roleId);
                daoMap.put("tarMenuId",StrKit.toString(x.get("upId")));
                daoMap.put("tarMoudleId",StrKit.toString(x.get("id")));
                AppRoleDao.delAppRoleByRole(daoMap);

                map.put("TAS_MENU_ID",StrKit.toString(x.get("upId")));
                map.put("TAR_MOUDLE_ID",StrKit.toString(x.get("id")));
                List<Map<String, Object>> manageList = AppRoleDao.queryShowManage(map);

                saveRole(manageList,roleId);

            } else if ("3".equals(type)) {

                Map<String,Object>map=new HashMap();
                Map<String,Object>daoMap=new HashMap<>();
                daoMap.put("tarRoleId",roleId);
                daoMap.put("tarMenuId",StrKit.toString(x.get("upId")));
                daoMap.put("tarMoudleId",StrKit.toString(x.get("id")));
                daoMap.put("tasFunId",StrKit.toString(x.get("id")));
                AppRoleDao.delAppRoleByRole(daoMap);

                map.put("ID",StrKit.toString(x.get("ID")));
                List<Map<String, Object>> manageList = AppRoleDao.queryShowManage(map);
                saveRole(manageList,roleId);
            }
        });
        return resMap;
    }
    //按钮2
    public Map<String,Object> Type2(String roleId, List<Map> list)
    {
        Map<String,Object>resMap=new HashMap<>();
        resMap.put("code","200");
        resMap.put("msg","配置成功");
        //根据角色ID删除
        Map<String,Object>daoMap=new HashMap<>();
        daoMap.put("tarRoleId",roleId);
        AppRoleDao.delAppRoleByRole(daoMap);

        //查询功能配置表
        List<Map<String, Object>> manageList = AppRoleDao.queryShowManage(new HashMap<>());
        log.error("manageList="+manageList);
        saveRole(manageList,roleId);
        return resMap;
    }
    //按钮3
    public Map<String,Object> Type3(String roleId, List<Map> list)
    {
        Map<String,Object>resMap=new HashMap<>();
        resMap.put("code","200");
        resMap.put("msg","配置成功");
        List<Map> selList=new ArrayList<>();
        list.forEach(x->{
            selList.addAll(AppRoleDao.queryAppRoleByUser(roleId,StrKit.toString(x.get("id"))));
        });
        StringBuilder str=new StringBuilder();
        if (null != selList && selList.size() > 0) {
            for (int i = 0; i < selList.size(); i++) {
                if (i!=selList.size()-1)
                { 
                    str.append(selList.get(i).get("name")).append(",");
                }else {
                    str.append(selList.get(i).get("name"));
                }  
            } 
            if (StrKit.isNotBlank(str.toString())||str.length()>0) { 
                resMap.put("code","500");
                resMap.put("msg", "已关联用户:" + str.toString());
                return resMap;
            }
        }else {
            list.forEach(x->{
                String type=StrKit.toString(x.get("type"));
                if ("1".equals(type)) {

                    Map<String,Object>daoMap=new HashMap<>();
                    daoMap.put("tarRoleId",roleId);
                    daoMap.put("tarMenuId",StrKit.toString(x.get("id")));
                    AppRoleDao.delAppRoleByRole(daoMap);

                } else if ("2".equals(type)) {

                    Map<String,Object>daoMap=new HashMap<>();
                    daoMap.put("tarRoleId",roleId);
                    daoMap.put("tarMenuId",StrKit.toString(x.get("upId")));
                    daoMap.put("tarMoudleId",StrKit.toString(x.get("id")));
                    AppRoleDao.delAppRoleByRole(daoMap);

                } else if ("3".equals(type)) {

                    Map<String,Object>map=new HashMap();
                    Map<String,Object>daoMap=new HashMap<>();
                    daoMap.put("tarRoleId",roleId);
                    daoMap.put("tarMoudleId",StrKit.toString(x.get("upId")));
                    daoMap.put("tasFunId",StrKit.toString(x.get("id")));
                    AppRoleDao.delAppRoleByRole(daoMap);

                }
            });
        }
        return resMap;
    }
    //按钮4
    public Map<String,Object> Type4(String roleId, List<Map> list)
    {
        Map<String,Object>resMap=new HashMap<>();
        resMap.put("code","200");
        resMap.put("msg","配置成功");
        List<Map<String, Object>> selList = AppRoleDao.queryAppRoleByUser(roleId, null);
        StringBuilder str=new StringBuilder();
        if (null != selList && selList.size() > 0) {
            for (int i = 0; i < selList.size(); i++) {
                if (i!=selList.size()-1)
                {
                    str.append(selList.get(i).get("name")).append(",");
                }else {
                    str.append(selList.get(i).get("name"));
                }
            }
            if (StrKit.isNotBlank(str.toString())||str.length()>0) {
                resMap.put("code","500");
                resMap.put("msg", "已关联用户:" + str.toString());
                return resMap;
            }
        }else {
            //根据角色ID删除
            Map<String,Object>daoMap=new HashMap<>();
            daoMap.put("tarRoleId",roleId);
            AppRoleDao.delAppRoleByRole(daoMap);


        }
        return resMap;
    }

    /**
     * 保存角色权限表
     * @param list
     * @param roleId
     */
    private void saveRole(List<Map<String,Object>>list,String roleId)
    {
        if (null!=list&&list.size()>0) {
            list.stream().forEach(x -> {
                AppRole appRole = new AppRole();
                appRole.setId(StrKit.uuid());
                appRole.setTarMoudleId(StrKit.toString(x.get("TAS_MOUDLE_ID")));
                appRole.setTarMenuId(StrKit.toString(x.get("TAS_MENU_ID")));
                appRole.setTarSeq(new BigDecimal(StrKit.toString(x.get("TAS_SEQ"))));
                appRole.setTasFunId(StrKit.toString(x.get("ID")));
                appRole.setTarRoleId(roleId);
                AppRoleDao.saveAppRoleByRole(appRole);
            });
        }
    }
}
