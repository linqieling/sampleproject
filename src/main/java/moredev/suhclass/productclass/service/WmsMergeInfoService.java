package moredev.suhclass.productclass.service;

import com.more.fw.api.result.Response;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;
import org.json.JSONObject;

/**
 * 描述：物料合并信息表Service接口
 *
 * @author suh
 * 2025-07-31
 */
public interface WmsMergeInfoService extends BaseService<WmsMergeInfo> {

    /**
     * 获取合并物料信息
     * @param data
     * @return
     */
    Response getMergeItemInfo(JSONObject data);

    /**
     * 合并物料
     * @param data
     * @return
     */
    Response mergeItem(JSONObject data,UserPrincipal userPrincipal);


    /**
     * 获取包装物料信息
     * @param data
     * @return
     */
    Response getPackItemInfo(JSONObject data);


    /**
     * 获取包装物料信息
     * @param data
     * @return
     */
    Response getContainerInfo(JSONObject data);
}