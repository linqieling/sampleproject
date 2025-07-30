package moredev.approle.dao;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.configinfo.mobilefactory.approle.model.entity.AppRole;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppRoleDao {

    private static final Log log = LogFactory.getLog(AppRoleDao.class);
 
    /*  
    查询  
     */ 
    public static List<Map<String, Object>> queryShowManage(Map<String,Object> map) {

        String sql="select * from T_APP_SHOWMANAGE WHERE 1=1 "; 
        if (StrKit.isNotBlank(StrKit.toString(map.get("TAS_MENU_ID"))))
        {
            sql+=" and TAS_MENU_ID='"+map.get("TAS_MENU_ID")+"'";
        }
        if (StrKit.isNotBlank(StrKit.toString(map.get("TAS_MOUDLE_ID"))))
        { 
            sql+=" and TAS_MOUDLE_ID='"+map.get("TAS_MOUDLE_ID")+"'";
        }
        if (StrKit.isNotBlank(StrKit.toString(map.get("TAS_MOUDLE_ID"))))
        { 
            sql+=" and ID='"+map.get("TAS_MOUDLE_ID")+"'";
        }
        log.error("sql=="+sql);
        return ServiceFacade.getDaoSupport().queryForMapList(sql);

    }
    /* 删除
    */
    public static int delAppRoleByRole (Map<String,Object> map) {

        log.error("map="+map);

        Map<String,Object> resMap=new HashMap<>();
        String sql="delete from T_APP_ROLE where 1=1 ";
        if (StrKit.isNotBlank(StrKit.toString(map.get("tarRoleId"))))
        {
            sql+=" and TAR_ROLE_ID='"+map.get("tarRoleId")+"'";
        }
        if (StrKit.isNotBlank(StrKit.toString(map.get("tarMenuId"))))
        {
            sql+=" and TAS_MENU_ID='"+map.get("tasFunId")+"'";
        }
        if (StrKit.isNotBlank(StrKit.toString(map.get("tasFunId"))))
        {
            sql+=" and TAS_FUN_ID='"+map.get("tasFunId")+"'";
        }
        if (StrKit.isNotBlank(StrKit.toString(map.get("tarMoudleId"))))
        {
            sql+=" and TAR_MOUDLE_ID='"+map.get("tarMoudleId")+"'";
        }
        log.error("sql="+sql);
        return ServiceFacade.getDaoSupport().executeSQL(sql);

    }

    /*
    保存
     */
    public static void saveAppRoleByRole(AppRole role) {
        ServiceFacade.getDaoSupport().insert(role);
    }

    /*
   查询用户角色
    */
    public static List<Map<String, Object>> queryAppRoleByUser(String roleId,String id) {
        if (StrKit.isNotBlank(id)&&!"".equals(id))
        {
            String selSql = " select t.role_id,t1.name from  sy_user_role t " + " left join sy_user t1 on t1.id=t.user_id "
                    + " where t.USER_ID in (select TAU_USER_ID from T_APP_USER A LEFT JOIN T_APP_SHOWMANAGE B " +
                    "ON B.ID = A.TAU_FUN_ID WHERE B.ID = ? OR B.TAS_MOUDLE_ID = ? OR B.TAS_MENU_ID = ?) " + " and t.ROLE_ID=? ";
            return ServiceFacade.getDaoSupport().queryForMapList(selSql,new Object[]{id,id,id,roleId});
        }else {
            String selSql = " select t.role_id,t1.name from  sy_user_role t " + " left join sy_user t1 on t1.id=t.user_id "
                    + " where t.USER_ID in (select TAU_USER_ID from T_APP_USER A LEFT JOIN T_APP_SHOWMANAGE B ON B.ID = A.TAU_FUN_ID ) "
                    + " and t.ROLE_ID=? ";
            return ServiceFacade.getDaoSupport().queryForMapList(selSql, new Object[] { roleId });
        }
    }
    /*
    查询角色对应的功能配置
    */
    public static List<Map<String, Object>> queryFunIdByRole(String roleId) {
      return ServiceFacade.getDaoSupport().queryForMapList("select TAS_FUN_ID from T_APP_ROLE where  TAR_ROLE_ID=? ",new Object[]{roleId});
    }

}
