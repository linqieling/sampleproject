package wrqcontroller;
import com.more.fw.api.result.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("webmvc/api/emp")
public class Empcheck extends wrqbase {
    private static final Logger LOGGER = LoggerFactory.getLogger(Empcheck.class);
    @PostMapping("/check")
    public Response checkEmp(@RequestBody EmpRequest empRequest) {
        try {
            // 打印日志
 
        LOGGER.info("------------------------校验员工号开始--------------------------------------");

        String emp = empRequest.getEmp();
        LOGGER.info("员工号: {}", emp);

        Map<String, Object> params = new HashMap<>();
        params.put("m_emp", emp);//输出当前制令单
        LOGGER.info("params：{}",params);
        checkEmp(params);
        return Response.success(emp + "过站成功");
    }catch (Exception e) {
            LOGGER.error("执行检验员工号出错，提示信息：{}",e.getMessage());
            return Response.fail( "MES提示，出现错误，信息：{}",e.getMessage());
        }


    }
}



