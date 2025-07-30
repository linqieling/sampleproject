package moredev.productionctrl.technology.materialconfiguration.service.impl;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialConfigurationCoAreaDao;
import moredev.productionctrl.technology.materialconfiguration.service.MaterialConfigurationCoAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * @ClassName: MaterialConfigurationCoAreaServiceImpl //类名
 * @Description: MaterialConfigurationCoAreaService接口实现类//描述 
 * @Authour: fxy
 * @Data: 2023/3/21 16:04
 */
@Service
public class MaterialConfigurationCoAreaServiceImpl extends BaseServiceImpl<CoArea> implements MaterialConfigurationCoAreaService {

    @Autowired
    MaterialConfigurationCoAreaDao coAreaDao;
    /*
     * @description:校验并获取线体数据
     * @param areaId
     * @param dataAuth
     * @param isValid
     * @param cheskSn
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:09
     */
    @Override
    @Transactional
    public Result getAreaInfoAndVerifyData(String areaId, String dataAuth, String isValid, String cheskSn) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String,Object> resMap = new HashMap<>();
        // 长度 
        int count = 0;
        //获取线体Sn
        String areaSn = this.coAreaDao.getAreaSnById(areaId,dataAuth);
        // 判断checkSn是否为空
        if(StrKit.isBlank(cheskSn)){
            cheskSn = areaSn;
        }
        count = this.coAreaDao.getAreaInfoAndVerifyData(areaSn,dataAuth,isValid,cheskSn).size();
        if (count == 0){
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("该线体下工作中心未绑定设备信息","default_module"),result);
        }
        count = this.coAreaDao.getAreaInfoAndVerifyData(cheskSn,dataAuth,isValid,areaSn).size();
        if (count == 0){
            return Result.fail("201",ServiceFacade.getMessageSource().getProText("该线体下工作中心未绑定设备信息","default_module"),result);
        }
        result = this.coAreaDao.getDeviceType(areaSn,dataAuth,isValid);
        resMap.put("deviceType",result);
        resMap.put("areaInfo",this.coAreaDao.find(areaId,"dataAuth","createTime","deptId","createUser","editUser","editTime"));
        return Result.success(ServiceFacade.getMessageSource().getProText("查询成功", "default_module"),resMap);
    }
}
