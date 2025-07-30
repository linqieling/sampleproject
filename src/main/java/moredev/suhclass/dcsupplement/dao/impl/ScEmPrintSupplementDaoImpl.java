package moredev.suhclass.dcsupplement.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.suhclass.dcsupplement.model.entity.ScEmPrintSupplement;

/**
 * 描述：电测补打标签记录表Dao接口实现类
 * @author lql
 * 2025-05-20
 */
public class ScEmPrintSupplementDaoImpl extends BaseDaoImpl<ScEmPrintSupplement>{

    protected final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

}