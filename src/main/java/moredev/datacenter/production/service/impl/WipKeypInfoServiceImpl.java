package moredev.datacenter.production.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.datacenter.production.dao.WipKeypInfoDao;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.datacenter.production.service.WipKeypInfoService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: WipKeypInfoServiceImpl //类名
 * @Description: 产品组件信息表Service接口实现类 //描述
 * @Authour: fxy
 * @Data: 2023/4/6 16:26
 */
@Service
public class WipKeypInfoServiceImpl extends BaseServiceImpl<WipKeypInfo> implements WipKeypInfoService {
    @Autowired
    private WipKeypInfoDao wipKeypInfoDao;
    /*
     * @description:产品追溯--产品SN树结构
     * @param jsonObject
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/4/6 16:33
     */
    @Override
    public Object proSnTreeInfo(JSONObject jsonObject, String dataAuth) {
        String proSn = StrKit.toString(jsonObject.get("proSn"));// 查询条件
        List<Map<String, Object>> dataList = wipKeypInfoDao.getProSnTreeInfo(proSn, null, "Y", dataAuth);
        List<Map<String, Object>> resList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(dataList)){
            Map map = new HashMap<>();
            map.put("id",proSn);
            map.put("key",proSn);
            map.put("title",proSn);
            map.put("value",proSn);
            map.put("parent",null);
            dataList = selectTree(dataList,dataAuth);
            map.put("children",dataList);
            resList.add(map);
            return Result.success("查询成功",resList);
        }else {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("查询SN无数据","default_module"));
        }
    }
    /*
     * @description:
     * @param proSn
     * @param resList
     * @param dataAuth
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: fxy
     * @time: 2023/4/6 17:44
     */
    public List<Map<String, Object>> selectTree(List<Map<String, Object>> resList, String dataAuth) {
        for (Map<String, Object> map : resList) {
            map.put("id",map.get("KEYP_SN"));
            map.put("key",map.get("KEYP_SN"));
            // 2024-04-24，林逸轩，#38651，组件展示格式修改，关键件名称-SN码
            map.put("title",map.get("ITEM_NAME") + "-" + map.get("KEYP_SN"));
            map.put("value",map.remove("KEYP_SN"));
            map.put("parent",map.remove("PRO_SN"));
            List<Map<String, Object>> list = wipKeypInfoDao.getProSnTreeInfo(StrKit.toString(map.get("id")), null, "Y", dataAuth);
            if (CollectionUtils.isNotEmpty(list)){
                list = selectTree(list,dataAuth);
                resList.addAll(list);
            }
        }
        return resList;
    }
	@Override
	public List<WipKeypInfo> getWipKeypInfo(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		return wipKeypInfoDao.getWipKeypInfo(proSn,dataAuth);
	}
}
