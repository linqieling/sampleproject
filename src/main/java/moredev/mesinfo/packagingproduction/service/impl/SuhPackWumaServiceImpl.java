package moredev.mesinfo.packagingproduction.service.impl;

import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import moredev.mesinfo.packagingproduction.service.SuhPackWumaService;
import moredev.mesinfo.packagingproduction.model.entity.SuhPackWuma;
import moredev.mesinfo.packagingproduction.dao.SuhPackWumaDao;

/**
 * 描述：无码打印标签记录表Service接口实现类
 *
 * @author lql
 * 2025-04-30
 */
@Service
public class SuhPackWumaServiceImpl extends BaseServiceImpl<SuhPackWuma> implements SuhPackWumaService {

    @Autowired
    private SuhPackWumaDao suhPackWumaDao;

}