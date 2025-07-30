package moredev.suhclass.productclass.service;

import com.more.fw.api.result.Result;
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
     * @param data
     * @return
     */
    public Object createDcSn(JSONObject data) {
        PrintDcSnDao dao = new PrintDcSnDao();
        return Result.success(dao.createDcSn(data));
    }

}
