package moredev.suhclass.productclass.service.impl;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.scm.ItemScmSync;
import moredev.suhclass.productclass.dao.WmsMergeInfoDao;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;
import moredev.suhclass.productclass.service.WmsMergeInfoService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.WriteBackPurchaseWarehousing;


/**
 * 描述：物料合并信息表Service接口实现类
 *
 * @author suh
 * 2025-07-31
 */
@Service
public class WmsMergeInfoServiceImpl extends BaseServiceImpl<WmsMergeInfo> implements WmsMergeInfoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WmsMergeInfoServiceImpl.class);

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
        Number packNum = data.getNumber("packNum");
        Number weghit = data.getNumber("weghit");
        BigDecimal packNum1 = new BigDecimal(packNum.toString());
        BigDecimal weghit1 = new BigDecimal(weghit.toString());

        List<Map<String,Object>> newItemList = wmsMergeInfoDao.getWmsMergeInfoList(newItemSn,"1");
        List<Map<String,Object>> oldItemList = wmsMergeInfoDao.getWmsMergeInfoList(oldItemSn,"1");

        if(oldItemList.size() == 0 || oldItemList.isEmpty()){
            return Result.fail("旧物料SN不存在，请检查库存是否有该物料！");
        }
        if(newItemList.size() == 0 || newItemList.isEmpty()){
            return Result.fail("新物料SN不存在，请检查库存是否有该物料！");
        }

        String newItemCode = newItemList.get(0).get("item_code").toString();//旧物料料号
        String newItemId = newItemList.get(0).get("id").toString();//旧物料id
        BigDecimal old_item_qty = (BigDecimal) oldItemList.get(0).get("item_qty");
        BigDecimal new_item_qty = (BigDecimal) newItemList.get(0).get("item_qty");

        //新sn不能大于标包数量，防止需要拆的数量大于旧sn数量  
        if (new_item_qty.compareTo(packNum1) > 0) {
            return Result.fail("新SN数量不能大于标包数量");
        }

        //判断两个标签合起来总数是否等于标包
        BigDecimal qtySum = old_item_qty.add(new_item_qty);
        String thirdItemSn = "";

        BigDecimal nNum = BigDecimal.ZERO;
        int print_num = 0;
        if (qtySum.compareTo(packNum1) < 0) {
            return Result.fail("两个标签数量总和达不到标包数量");
        } else if (qtySum.compareTo(packNum1) > 0) {
            //拆标签，拆出被合并标签
            //多余数量
            BigDecimal dNum = qtySum.subtract(packNum1);
            //需要合并的数量
            nNum = old_item_qty.subtract(dNum);
            String mNumStr = nNum.toString();
            //第三个标签
            thirdItemSn = oldItemSn + "__1";
            String oldItemCount = oldItemList.get(0).get("item_qty").toString();

            //调用物料拆分存储过程
            Map<String,Object> result1 = wmsMergeInfoDao.splitCheckNewSnAct(oldItemSn,
                    thirdItemSn,userPrincipal.getDataAuth(),mNumStr,oldItemCount,userPrincipal.getLoginName(),"WMSKN002",
                    "192.168.10.29","zh_CN");

            if (result1.isEmpty()){
                return Result.fail("400","拆分失败：存储过程异常");
            }

            if(result1.get("RES").toString().contains("NG")){
                return Result.fail("400","拆分失败："+result1.get("RES").toString());
            }
            List<Map<String,Object>> thirdItemList = wmsMergeInfoDao.getWmsMergeInfoList(thirdItemSn,"1");
            //打印一张还是两张
            print_num = 2;
        } else {
            nNum = old_item_qty;
            //没拆标签就把旧标签合并掉
            thirdItemSn = oldItemSn;
            //打印一张还是两张
            print_num = 1;
        }
        //调用物料合并存储过程，把第三张标签合并掉
        Map<String,Object> result = wmsMergeInfoDao.mergeCheckNewSnAct(userPrincipal.getDataAuth(),thirdItemSn,newItemSn,
                newItemCode,newItemId,"","WMSKN002",
                "192.168.10.29",userPrincipal.getLoginName(),"zh_CN");
        System.out.println("result:"+result.get("RES").toString());
        if (result.isEmpty()){
            return Result.fail("400","合并失败：存储过程异常");
        }
        if(result.get("RES").toString().contains("NG")){
            return Result.fail("400","合并失败："+result.get("RES").toString());
        } else {
            //添加物料合并信息
            WmsMergeInfo mergeInfo = new WmsMergeInfo();
            mergeInfo.setId(SyncBase.GetUUid());
            mergeInfo.setDeptId(userPrincipal.getDeptId());
            mergeInfo.setCreateUser(userPrincipal.getUserId());
            mergeInfo.setDataAuth(userPrincipal.getDataAuth());
            mergeInfo.setDataVersion(0L);
            //新sn
            mergeInfo.setItemSn(newItemSn);
            mergeInfo.setMergeSn(newItemSn);
            mergeInfo.setOldNum(new_item_qty);
            mergeInfo.setNewNum(new_item_qty.add(nNum));
            mergeInfo.setMoNumber(oldItemList.get(0).get("in_doc").toString());
            wmsMergeInfoDao.addWmsMergeInfo(mergeInfo);
            //旧sn
            mergeInfo.setId(SyncBase.GetUUid());
            mergeInfo.setItemSn(oldItemSn);
            mergeInfo.setOldNum(old_item_qty);
            mergeInfo.setNewNum(old_item_qty.subtract(nNum));
            wmsMergeInfoDao.addWmsMergeInfo(mergeInfo);

            //修改库存物料的重量，新标签数量
            String sql = "update T_WMS_STOCK_INFO set weight = ? where item_sn = ? ";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{weghit1,newItemSn});

            return Result.success(print_num);
        }

    }



}