package moredev.mesinfo.productionplan.productiontasks.service.impl;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.mesinfo.productionplan.productiontasks.dao.MaterialOnlineDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;
import moredev.mesinfo.productionplan.productiontasks.service.MaterialOnlineService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: MaterialOnlineServiceImpl //类名
 * @Description: 制令单在线料站表服务接口实现类 //描述
 * @Authour: fxy
 * @Data: 2023/3/30 16:23
 */
@Service
public class MaterialOnlineServiceImpl extends BaseServiceImpl<CoMaterialOnline> implements MaterialOnlineService {
    @Autowired
    MaterialOnlineDao materialOnlineDao;
    /* 
     * @description:获取在线料表子表数据
     * @param dataId
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/30 16:46
     */
    @Override
    public Object getItemReplaceForMainId(String dataId, String dataAuth) {
        Map<String,Object> tempMap = materialOnlineDao.getBomCodeVer(dataId);
        String modelCodeId = "";
        String modelVer = "";
        String ProjectId = "";
        String ItemCodeId = "";
        List list = new ArrayList<>();
        if (MapUtils.isNotEmpty(tempMap)) {
            modelCodeId = StrKit.toString(tempMap.get("MODEL_CODE_ID"));
            modelVer = StrKit.toString(tempMap.get("MODEL_VER"));
            ProjectId = StrKit.toString(tempMap.get("PROJECT_ID"));
            ItemCodeId = StrKit.toString(tempMap.get("ITEM_CODE_ID"));
            list = materialOnlineDao.getEditBomDetailReplace(modelCodeId, modelVer, ProjectId, ItemCodeId, dataAuth);
        }
        if (CollectionUtils.isEmpty(list)){
            return Result.fail(ServiceFacade.getMessageSource().getProText("未查找到数据","default_module"));
        }else {
            return Result.success(ServiceFacade.getMessageSource().getProText("查询成功", "default_module"),list);
        }
    }
    /*
     * @description:新增在线物料变更记录
     * @param map
     * @param dataAuth
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/4/4 14:57
     */
    @Override
    @Transactional
    public Object addMaterialChangeLog(Map map, String dataAuth) {
        return null;
    }
}
