package moredev.mesinfo.packagingproduction.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import org.springframework.stereotype.Repository;
import moredev.mesinfo.packagingproduction.model.entity.SuhPackWuma;
import moredev.mesinfo.packagingproduction.dao.SuhPackWumaDao;

/**
 * 描述：无码打印标签记录表Dao接口实现类
 * @author lql
 * 2025-04-30
 */
@Repository
public class SuhPackWumaDaoImpl extends BaseDaoImpl<SuhPackWuma> implements SuhPackWumaDao {

    protected final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

}