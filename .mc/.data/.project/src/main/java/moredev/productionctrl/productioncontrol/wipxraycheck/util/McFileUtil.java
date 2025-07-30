package moredev.productionctrl.productioncontrol.wipxraycheck.util;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.storage.StorageService;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

/**
 *
 * @ClassName: McFileUtil
 * @Description:文件
 * @author 江楚
 */
public class McFileUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(McFileUtil.class);
    private static final StorageService storageService = ServiceFacade.getStorageService();
    /**
     *
     * @MethodName: deleteFile
     * @Description:文件删除
     * @author panshaoping
     * @date 2022-12-30 15:01:14
     * @param fileId 文件id
     * @param filePath  文件保存路径
     */
    public static void deleteFile(String fileId,String filePath) {
        try {
            storageService.deleteProtectFile(filePath);
            storageService.deletePublicFile(filePath);
            //
            String sql= "delete from ms_upload_file where id = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql,fileId);
        } catch (StorageException e) {
            // TODO Auto-generated catch block
            LOGGER.info("存储文件删除失败,异常信息:{}"+ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("存储文件删除失败", "default_module"));
        }

    }
    /**
     *
     * @MethodName: getFileGroupId
     * @Description:二开通用的获取FileGroupId
     * @author panshaoping
     * @date 2023-01-03 17:06:02
     * @param tableName sql表名
     * @param filterField 填过滤字段SQL字段名,单表用id,父子关系用pid
     * @param filterFieldValue 填过滤字段,id || pid
     * @return fileGroupId 做关联关系的id
     */
    public static String getFileGroupId(String tableName,String filterField,String filterFieldValue) {
        String sql="select FILE_GROUP_ID from "+tableName+" where "+filterField+" = ?";
        List<Map<String, Object> > mapList = MapKeyToUpperCase.upperCaseMapList(ServiceFacade.getDaoSupport().queryForMapList(sql,filterFieldValue));
        String fileGroupId ="";
        for (Map<String, Object> map : mapList) {
            Object obj = map.get("FILE_GROUP_ID");
            if (StrKit.isNotBlank(obj)) {
                fileGroupId=obj.toString();
                break;
            }
        }
        if (StrKit.isBlank(fileGroupId)) {
            fileGroupId=IdKit.fastSimpleUUID();
        }
        return fileGroupId;
    }
    /**
     *
     * @MethodName: updateFileGroupId
     * @Description:自定义页面,上传附件的时候,调用.设置文件关联关系
     * @author panshaoping
     * @date 2022-12-30 08:58:42
     * @param fileGroupId 文件分组id
     * @param fileId  文件id
     */
    public static void updateFileGroupId(String fileGroupId,String fileId) {
        ServiceFacade.getDaoSupport().executeSQL("update ms_upload_file set DATA_ID = ? , GROUP_ID = ? where id = ? ",new Object[] {fileGroupId,fileGroupId,fileId});
    }
}
