package moredev.productionctrl.technology.materialconfiguration.service;

import com.more.fw.api.result.Result;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.mesinfo.productionctrl.technology.materiallist.model.entity.CoMaterialTable;
import moredev.productionctrl.technology.materialconfiguration.qo.MaterialProQo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
/**
 * @ClassName: CoMaterialTableService //类名
 * @Description: CoMaterialTableService服务接口//描述
 * @Authour: fxy
 * @Data: 2023/3/21 16:04
 */ 
public interface CoMaterialTableService  extends BaseService<CoMaterialTable> {
    /*
     * @description:查询是否有重复的料站编码
     * @param map
     * @param dataAuth
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:10
     */
    Result querySameCode(Map<String,Object> map, String dataAuth);
    /*
     * @description:将指定id的料站编码设置为无效
     * @param id
     * @param dataAuth
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:10
     */
    Result setNoValidById(String id,String dataAuth);
    /*
     * @description:料站表设置保存校验数据
     * @param map
     * @param dataAuth
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:10
     */
    Result dataCheck(Map<String, Object> map, String dataAuth);
    /*
     * @description:料站信息Excel导入解析
     * @param multipartFile
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/3/24 14:10
     */
    Object fileParsing (MultipartFile multipartFile);
    /*
     * @description:料站信息程式导入解析
     * @param materialProQo
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/24 14:11
     */
    Object materialPImport (MaterialProQo materialProQo,String dataAuth);
    /* 
     * @description:料站表设置修改校验数据
     * @param map
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/28 16:42
     */
    Object dataCheckForEdit(Map<String, Object> map, String dataAuth);
    /*
     * @description:打开复制页面时获取数据
     * @param checkId
     * @param dataAuth
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/3/29 10:59
     */
    Object getCopyData(String checkId, String dataAuth);
}
     