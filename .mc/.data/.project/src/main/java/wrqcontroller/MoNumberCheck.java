package wrqcontroller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.*;
 
@RestController
@RequestMapping("webmvc/api/Monumber")
public class MoNumberCheck extends wrqbase {
    private static final Logger LOGGER = LoggerFactory.getLogger(MoNumberCheck.class);
    @PostMapping("/check")
    public MoNumberResponse checkMoNumber(@RequestBody MoNumberRequest moNumberRequest) {
        // 打印日志
        LOGGER.info("------------------------制令单获取预计时间开始--------------------------------------");
 
        String workid = moNumberRequest.getid();
        LOGGER.info("制令单id: {}", workid);
 
        Map<String, Object> map = new HashMap<>();
        map.put("ID", workid);
        String DOCNO = getGOD("T_PM_MO_BASE", map, "MO_NUMBER");
        String worknoid = getGOD("T_PM_MO_BASE", map, "PROJECT_ID");
        LOGGER.info("工单id: {}", worknoid);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("ID", worknoid);
        String dateStr = getGOD("T_PM_PROJECT_BASE", map2, "PLAN_START");
        String DOCNO2 = getGOD("T_PM_PROJECT_BASE", map2, "PROJECT_NO");
 
        LOGGER.info("制令单: {}", DOCNO);
        LOGGER.info("预计开工时间为{}",dateStr); 
 
  
        MoNumberResponse moNumberResponse = new MoNumberResponse();
        moNumberResponse.setPlanStartDate(parseDate(dateStr));

  
        return moNumberResponse;

    }
}




