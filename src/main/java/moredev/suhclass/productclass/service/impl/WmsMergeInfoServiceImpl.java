package moredev.suhclass.productclass.service.impl;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.suhclass.productclass.dao.WmsMergeInfoDao;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;
import moredev.suhclass.productclass.service.WmsMergeInfoService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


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
        String type = data.getString("type");
        List<Map<String,Object>> itemList = wmsMergeInfoDao.getWmsMergeInfoListNew(itemSn,mergeType,type);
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
        JSONArray selectedRowsArr = data.getJSONArray("selectedRows");
        List<Map<String, Object>> selectedRows = new ArrayList<>();
        String type = data.getString("type");
        List<String> selectNewSn = new ArrayList<>();
        //判断勾选是否有新旧sn 
        String isOldSn = "";
        String isNewSn = "";
        String newBox = "";//单袋旧标签外箱标签专用
        String oldBox = "";//单袋旧标签外箱标签专用
        //选中物料勾选
        for (int k = 0; k < selectedRowsArr.length(); k++){
            JSONObject v = selectedRowsArr.getJSONObject(k);
            if (v.getInt("status") == 1){
                isNewSn = "Y";
                newItemSn = ("1".equals(type)) ? v.getString("pack_sn"):newItemSn;//扫码的sn
                selectNewSn.add(v.getString("item_sn"));
            }
            if (v.getInt("status") == 2){
                isOldSn = "Y";
                oldItemSn = ("1".equals(type)) ? v.getString("pack_sn"):oldItemSn;//扫码的sn
            }

//            Map<String, Object> rowMap = new HashMap<>();
//            for (String key : v.keySet()) {
//                rowMap.put(key, v.get(key));
//            }
//            selectedRows.add(rowMap);
        }
        String selectNewSnAll = selectNewSn.stream().map(c -> "'" + c + "'").collect(Collectors.joining(","));

        if (!isOldSn.equals("Y")){
            return Result.fail("请勾选右边需要合并的旧物料SN！");
        }
        if (!isNewSn.equals("Y")){
            return Result.fail("请勾选右边需要合并的新物料SN！");
        }

        //找相关类型的标签数据
        List<Map<String,Object>> newItemList = wmsMergeInfoDao.getWmsMergeInfoListNew(newItemSn,(!type.equals("1"))?"2":"1", type);
        List<Map<String,Object>> oldItemList = wmsMergeInfoDao.getWmsMergeInfoListNew(oldItemSn,(!type.equals("1"))?"2":"1", type);

        if(oldItemList.size() == 0 || oldItemList.isEmpty()){
            return Result.fail("旧物料SN不存在，请检查库存是否有该物料！");
        }
        if(newItemList.size() == 0 || newItemList.isEmpty()){
            return Result.fail("新物料SN不存在，请检查库存是否有该物料！");
        }

        String newItemCode = newItemList.get(0).get("item_code").toString();
        String oldItemCode = oldItemList.get(0).get("item_code").toString();//旧物料料号
        if (!newItemCode.equals(oldItemCode)) {
            return Result.fail("新旧sn物料不一致"); 
        }

        BigDecimal old_item_qty = (!type.equals("1"))?BigDecimal.valueOf((Long) oldItemList.get(0).get("item_qty")):(BigDecimal) oldItemList.get(0).get("item_qty");
        BigDecimal new_item_qty = (!type.equals("1"))?BigDecimal.valueOf((Long) newItemList.get(0).get("item_qty")):(BigDecimal) newItemList.get(0).get("item_qty");


        BigDecimal nNum =  BigDecimal.ZERO;//数量差
        BigDecimal print_num = BigDecimal.ZERO;//打印数量（标包（箱））


        BigDecimal newXianNum = BigDecimal.ZERO;
        BigDecimal oldXianNum = BigDecimal.ZERO;
        Map<String,Object> pcResult = new HashMap<>();;
        if (type.equals("1")) { //批次合并 (EPB)
            pcResult = pcMerge(newItemList, oldItemList, old_item_qty, new_item_qty, packNum1,oldItemSn, newItemSn, newItemCode, userPrincipal);
            if(!pcResult.get("code").equals("200")){
                return Result.fail(pcResult.get("msg").toString());
            }
            nNum =  (BigDecimal) pcResult.get("nNum");//数量差

            LOGGER.info("尾数合并返回值newItemSn:{}",newItemSn);
            newXianNum = new_item_qty.add(nNum);
            oldXianNum = old_item_qty.subtract(nNum);

            print_num = oldXianNum.compareTo(BigDecimal.ZERO) == 0 ? new BigDecimal(1) : new BigDecimal(2);//打印数量,判断一张还是两张（箱）

        } else  { //修改容器，一二层
            //将选中的容器修改父级容器
            String sql1 = "";
            if (type.equals("2")) {  //二层容器合并
                String sql = "update t_wms_stock_info set pack_second = ? where pack_first in ("+ selectNewSnAll +")";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {oldItemSn});
                //算勾选sn数量
                sql1 = "select count(item_qty) as item_qty from t_wms_stock_info where pack_first in ("+ selectNewSnAll +")";
            } else { //一层容器合并
                String packSecond = oldItemList.get(0).get("pack_second").toString();
                String sql = "update t_wms_stock_info set pack_first = ?, pack_second = ? where item_sn in ("+ selectNewSnAll +")";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {oldItemSn,packSecond});
                //算勾选sn数量
                sql1 = "select count(item_qty) as item_qty from t_wms_stock_info where item_sn in ("+ selectNewSnAll +")";
            }

            List<Map<String,Object>> qtyList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {});

            nNum =  BigDecimal.valueOf((Long) qtyList.get(0).get("item_qty"));//数量差


            newXianNum = new_item_qty.subtract(nNum);
            oldXianNum = old_item_qty.add(nNum);
            if (type.equals("2")) {
                print_num = newXianNum.compareTo(BigDecimal.ZERO) == 0 ? new BigDecimal(1) : new BigDecimal(2);//打印数量,判断一张还是两张（箱）
            } else {
                //打印数量,判断两张还是四张（袋和箱）
                if (newXianNum.compareTo(BigDecimal.ZERO) == 0) {
                    print_num = new BigDecimal(2);
                    newBox = newItemList.get(0).get("pack_second").toString();
                    oldBox = oldItemList.get(0).get("pack_second").toString();;//单袋旧标签外箱标签专用
                } else {
                    print_num = new BigDecimal(4);
                    newBox = newItemList.get(0).get("pack_second").toString();;//单袋旧标签外箱标签专用
                    oldBox = oldItemList.get(0).get("pack_second").toString();;//单袋旧标签外箱标签专用
                }

            }

        }

        LOGGER.info("尾数合并返回值:{}",pcResult);


        //添加物料合并信息
        WmsMergeInfo mergeInfo = new WmsMergeInfo();
        mergeInfo.setId(SyncBase.GetUUid());
        mergeInfo.setDeptId(userPrincipal.getDeptId());
        mergeInfo.setCreateUser(userPrincipal.getUserId());
        mergeInfo.setDataAuth(userPrincipal.getDataAuth());
        mergeInfo.setDataVersion(0L);
        mergeInfo.setMergeType("1");
        mergeInfo.setItemCode(newItemCode);
        //新sn 
        mergeInfo.setItemSn(newItemSn);
        mergeInfo.setMergeSn(newItemSn);
        mergeInfo.setOldNum(new_item_qty); 
        mergeInfo.setNewNum(newXianNum);
        mergeInfo.setMoNumber(oldItemList.get(0).get("in_doc").toString());
        wmsMergeInfoDao.addWmsMergeInfo(mergeInfo);
        //旧sn
        mergeInfo.setId(SyncBase.GetUUid());
        mergeInfo.setItemSn(oldItemSn);
        mergeInfo.setOldNum(old_item_qty);
        mergeInfo.setNewNum(oldXianNum);
        wmsMergeInfoDao.addWmsMergeInfo(mergeInfo);

        //修改库存物料的重量，新标签数量  
        String sql = "update T_WMS_STOCK_INFO set weight = ? where (item_sn = ? or pack_second = ? or pack_first = ?) ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{weghit1,newItemSn,oldItemSn,oldItemSn});
        Map<String, Object> resultMap = new HashMap<String, Object>();
        resultMap.put("print_num", print_num);
        resultMap.put("newBox", newBox);
        resultMap.put("oldBox", oldBox);
        return Result.success(resultMap);
 
    }



    /**
     * 批次合并
     * @param
     * @param
     * @return
     * @throws Exception
     */
    public  Map<String,Object> pcMerge(List<Map<String,Object>> newItemList, List<Map<String,Object>> oldItemList, BigDecimal oldItemQty,
                                       BigDecimal newItemQty, BigDecimal packNum, String oldItemSn, String newItemSn, String newItemCode, UserPrincipal userPrincipal) {
        Map<String, Object> resultMap = new HashMap<>();
        String newItemId = newItemList.get(0).get("id").toString();//旧物料id
        BigDecimal old_item_qty = oldItemQty;
        BigDecimal new_item_qty = newItemQty;

        //新sn不能大于标包数量，防止需要拆的数量大于旧sn数量
        if (new_item_qty.compareTo(packNum) > 0) {
            resultMap.put("code", "-1");
            resultMap.put("msg", "新SN数量不能大于标包数量");
            return resultMap;
//            return Result.fail("新SN数量不能大于标包数量");
        }

        //判断两个标签合起来总数是否等于标包
        BigDecimal qtySum = old_item_qty.add(new_item_qty);
        String thirdItemSn = "";

        BigDecimal nNum = BigDecimal.ZERO;
        BigDecimal print_num = BigDecimal.ZERO;
        if (qtySum.compareTo(packNum) < 0) {
            resultMap.put("code", "-1");
            resultMap.put("msg", "两个标签数量总和达不到标包数量");
            return resultMap;
//            return Result.fail("两个标签数量总和达不到标包数量");
        } else if (qtySum.compareTo(packNum) > 0) {
            //拆标签，拆出被合并标签
            //多余数量
            BigDecimal dNum = qtySum.subtract(packNum);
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
                resultMap.put("code", "-1");
                resultMap.put("msg", "拆分失败：存储过程异常");
                return resultMap;
//                return Result.fail("400","拆分失败：存储过程异常");
            }

            if(result1.get("RES").toString().contains("NG")){
                resultMap.put("code", "-1");
                resultMap.put("msg", "拆分失败："+result1.get("RES").toString());
                return resultMap;
//                return Result.fail("400","拆分失败："+result1.get("RES").toString());
            }
            List<Map<String,Object>> thirdItemList = wmsMergeInfoDao.getWmsMergeInfoList(thirdItemSn,"1");
            //打印一张还是两张
            print_num = BigDecimal.valueOf(2);;
        } else {
            nNum = old_item_qty;
            //没拆标签就把旧标签合并掉
            thirdItemSn = oldItemSn;
            //打印一张还是两张
            print_num = BigDecimal.valueOf(1);;
        }
        //调用物料合并存储过程，把第三张标签合并掉
        Map<String,Object> result = wmsMergeInfoDao.mergeCheckNewSnAct(userPrincipal.getDataAuth(),thirdItemSn,newItemSn,
                newItemCode,newItemId,"","WMSKN002",
                "192.168.10.29",userPrincipal.getLoginName(),"zh_CN");

        if (result.isEmpty()){
            resultMap.put("code", "-1");
            resultMap.put("msg", "合并失败：存储过程异常");
            return resultMap;
        }
        if(result.get("RES").toString().contains("NG")){
            resultMap.put("code", "-1");
            resultMap.put("msg", "合并失败："+result.get("RES").toString());
            return resultMap;
        }

        resultMap.put("code", "200");
        resultMap.put("msg", "回传成功");
        resultMap.put("print_num", print_num);
        resultMap.put("nNum", nNum);
        resultMap.put("result", result);

        return resultMap;
    }

    @Override
    public Response getPackItemInfo(JSONObject data) {
        String itemSn = data.getString("itemSn");
        String mergeType = data.getString("mergeType");
        List<Map<String,Object>> itemList = wmsMergeInfoDao.getWmsPackInfoList(itemSn,mergeType);
        return Result.success(itemList);
    }

    @Override
    public Response getContainerInfo(JSONObject data) {
        String itemSn = data.getString("itemSn");
        String mergeType = data.getString("mergeType");
        List<Map<String,Object>> itemList = wmsMergeInfoDao.getContainerInfoList(itemSn,mergeType);
        return Result.success(itemList);
    }


}