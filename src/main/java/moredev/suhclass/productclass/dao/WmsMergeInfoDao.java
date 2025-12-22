package moredev.suhclass.productclass.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;

import java.util.List;
import java.util.Map;

/**
 * 描述：物料合并信息表Dao接口
 * @author suh
 * 2025-07-31
 */
public interface WmsMergeInfoDao extends BaseDao<WmsMergeInfo> {

    /**
     * 获取合并物料信息  
     * @param itemSn
     * @param mergeType
     * @return
     */
    List<Map<String,Object>> getWmsMergeInfoList(String itemSn,String mergeType);


    List<Map<String,Object>> getWmsMergeInfoListNew(String itemSn,String mergeType,String type);



    /**
     * 调用合并物料存储过程
     * @param dataAuth
     * @param newItemSn
     * @param oldItemSn
     * @param oldItemCode
     * @param oldItemCodeId
     * @param newItemCount
     * @param curCmdCode
     * @param deviceSn
     * @param emp
     * @param lang
     * @return
     */
    Map<String, Object> mergeCheckNewSnAct(String dataAuth, String newItemSn, String oldItemSn, String oldItemCode,
                                           String oldItemCodeId, String newItemCount, String curCmdCode, String deviceSn, String emp, String lang);


    /**
     * 调用拆分物料存储过程 
     * @param dataAuth
     * @param newItemSn
     * @param oldItemSn
     * @param mNum
     * @param emp
     * @param oldItemCount
     * @param curCmdCode
     * @param deviceSn
     * @param lang
     * @return
     */
    Map<String, Object> splitCheckNewSnAct(String oldItemSn, String newItemSn, String dataAuth, String mNum, String oldItemCount, String emp, String curCmdCode, String deviceSn, String lang);

    /**
     * 新增物料合并信息
      * @param mergeInfo
     */
    void addWmsMergeInfo(WmsMergeInfo mergeInfo);



    /**
     * 获取合并物料信息
     * @param itemSn
     * @param mergeType
     * @return
     */
    List<Map<String,Object>> getWmsPackInfoList(String itemSn,String mergeType);

    /**
     * 获取合并物料信息
     * @param itemSn
     * @param mergeType
     * @return
     */
    List<Map<String,Object>> getContainerInfoList(String itemSn,String mergeType);


}