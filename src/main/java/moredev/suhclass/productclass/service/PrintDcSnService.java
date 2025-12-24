package moredev.suhclass.productclass.service;

import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.suhclass.productclass.dao.PrintDcSnDao;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.springframework.stereotype.Service;



@Service
public class PrintDcSnService {

    private final Log log = LogFactory.getLog(PrintDcSnService.class);

    /**
     * 通过批次号生成电测条码   
     * @param userPrincipal
     * @param data
     * @return
     */
    public Object createDcSn(JSONObject data, UserPrincipal userPrincipal) {
        PrintDcSnDao dao = new PrintDcSnDao();
        return Result.success(dao.createDcSn(data, userPrincipal));
    }


    /**
     * 通过批次号生成电测条码 
     * @param userPrincipal
     * @param data
     * @return 
     */
    public Object createDcSnNew(JSONObject data, UserPrincipal userPrincipal) {
        PrintDcSnDao dao = new PrintDcSnDao();
        return Result.success(dao.createDcSnNew(data, userPrincipal));
    }

    /**
     * 对标标签过站
     * @param userPrincipal
     * @param data
     * @return
     */
    public Object dbTransit(JSONObject data, UserPrincipal userPrincipal) {
        PrintDcSnDao dao = new PrintDcSnDao();
        return Result.success(dao.dbTransit(data, userPrincipal));
    }


    /**
     * 单个打印
     * @param userPrincipal
     * @param data
     * @return
     */
    public Object singlePrint(JSONObject data, UserPrincipal userPrincipal) {
        PrintDcSnDao dao = new PrintDcSnDao();
        return Result.success(dao.singlePrint(data, userPrincipal));
    }

    /**
     * 物料带出版本号
     * @param data
     * @return
     */
    public Object printVersion(JSONObject data) {
        PrintDcSnDao dao = new PrintDcSnDao();
        return Result.success(dao.printVersion(data));
    }


}
