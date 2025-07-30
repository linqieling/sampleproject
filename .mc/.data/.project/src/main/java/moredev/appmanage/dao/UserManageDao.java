package moredev.appmanage.dao;

import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.sdk.ServiceFacade;
import moredev.common.cls.commonmode.CommonDao;
import moredev.configinfo.mobilefactory.appuser.model.entity.AppUser;

import java.util.Map;

public class UserManageDao{

    public static void saveUserManage(AppUser user) {

        ServiceFacade.getDaoSupport().insert(user);
    }
    public static void delUserManage(AppUser user) {
 
        ServiceFacade.getDaoSupport().delete(user);
    }

    public static void delUserManageByUser(String userId) {

        ServiceFacade.getDaoSupport().executeSQL("delete from T_APP_USER where TAU_USER_ID=? ",userId);
    }
} 
  