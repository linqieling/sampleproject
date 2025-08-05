package moredev.suhclass.productclass.service.impl;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.suhclass.productclass.dao.WmsMergeInfoDao;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;
import moredev.suhclass.productclass.service.WmsMergeInfoService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.util.List;
import java.util.Map;

/**
 * 描述：物料合并信息表Service接口实现类
 *
 * @author suh
 * 2025-07-31
 */
@Service
public class WmsMergeInfoServiceImpl extends BaseServiceImpl<WmsMergeInfo> implements WmsMergeInfoService {

    @Autowired
    private WmsMergeInfoDao wmsMergeInfoDao;

    @Override
    public Response getMergeItemInfo(JSONObject data){
        String itemSn = data.getString("itemSn");
        String mergeType = data.getString("mergeType");
        List<Map<String,Object>> itemList = wmsMergeInfoDao.getWmsMergeInfoList(itemSn,mergeType);
        return Result.success(itemList);
    }

    @Override
    public Response mergeItem(JSONObject data,UserPrincipal userPrincipal) {
        String newItemSn = data.getString("newItemSn");
        String oldItemSn = data.getString("oldItemSn");
        List<Map<String,Object>> itemList = wmsMergeInfoDao.getWmsMergeInfoList(oldItemSn,"1");
        if(itemList.size() == 0 || itemList.isEmpty()){
            return Result.fail("旧物料SN不存在，请检查库存是否有该物料！");
        }
        String oldItemCode = itemList.get(0).get("item_code").toString();//旧物料料号
        String oldItemId = itemList.get(0).get("id").toString();//旧物料id
        //调用物料合并存储过程
        Map<String,Object> result = wmsMergeInfoDao.mergeCheckNewSnAct(userPrincipal.getDataAuth(),newItemSn,oldItemSn,
                oldItemCode,oldItemId,"","WMSKN002",
                "192.168.10.29",userPrincipal.getLoginName(),"zh_CN");
        System.out.println("result:"+result.get("RES").toString());
        if (result.isEmpty()){
            return Result.fail("400","合并失败：存储过程异常");
        }
        if(result.get("RES").toString().contains("NG")){
            return Result.fail("400","合并失败："+result.get("RES").toString());
        }
        //添加物料合并信息
        WmsMergeInfo mergeInfo = new WmsMergeInfo();
        mergeInfo.setId(SyncBase.GetUUid());
        mergeInfo.setDeptId(userPrincipal.getDeptId());
        mergeInfo.setCreateUser(userPrincipal.getUserId());
        mergeInfo.setDataAuth(userPrincipal.getDataAuth());
        mergeInfo.setDataVersion(0L);
        mergeInfo.setItemSn(newItemSn);
        mergeInfo.setMergeSn(oldItemSn);
        mergeInfo.setMoNumber(itemList.get(0).get("in_doc").toString());
        wmsMergeInfoDao.addWmsMergeInfo(mergeInfo);
        mergeInfo.setId(SyncBase.GetUUid());
        mergeInfo.setItemSn(oldItemSn);
        wmsMergeInfoDao.addWmsMergeInfo(mergeInfo);
        return Result.success("合并成功");
    }



}