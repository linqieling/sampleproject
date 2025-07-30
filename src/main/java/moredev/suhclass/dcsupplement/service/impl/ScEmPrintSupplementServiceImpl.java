package moredev.suhclass.dcsupplement.service.impl;

import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import moredev.suhclass.dcsupplement.dao.ScEmPrintSupplementDao;
import moredev.suhclass.dcsupplement.service.ScEmPrintSupplementService;
import moredev.suhclass.dcsupplement.model.entity.ScEmPrintSupplement;

/**
 * 描述：电测补打标签记录表Service接口实现类
 *
 * @author lql
 * 2025-05-20
 */
@Service
public class ScEmPrintSupplementServiceImpl extends BaseServiceImpl<ScEmPrintSupplement> implements ScEmPrintSupplementService {

    @Autowired
    private ScEmPrintSupplementDao scEmPrintSupplementDao;

}