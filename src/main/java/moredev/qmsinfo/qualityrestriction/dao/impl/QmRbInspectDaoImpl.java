package moredev.qmsinfo.qualityrestriction.dao.impl;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.devicemanagementsystem.equipmentmaintenance.devicecheckoutinfo.model.entity.CoDeviceCheckoutInfo;
import moredev.qmsinfo.qualityrestriction.dao.QmRbInspectDao;
import moredev.qmsinfo.qualityrestriction.model.entity.ErrorCollectData;
import moredev.qmsinfo.qualityrestriction.model.entity.ErrorProofDevice;
import moredev.qmsinfo.qualityrestriction.model.entity.ErrorProofSample;

import moredev.qmsinfo.qualityrestriction.model.entity.RbQcInfoLog;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName QmRbInspectDaoImpl
 * @Description TODO
 * @Author wy
 * @Date 2024/5/31 9:34
 * @Version 1.0
 */
@Repository
public class QmRbInspectDaoImpl implements QmRbInspectDao {
  private  DaoSupport daoSupport=ServiceFacade.getDaoSupport();
    @Override
    public List<ErrorProofSample> queryErrorProofSample(List<String> collectErrorProofId) {
        IWrapper<ErrorProofSample> errorProofSampleBomWrapper = WrapperBuilder.create(ErrorProofSample.class).in(ErrorProofSample::getId,collectErrorProofId);


          return  daoSupport.queryForBeanList(errorProofSampleBomWrapper);
    }

    @Override
    public List<ErrorCollectData> queryErrorCollectData(List<String> errorProofIds) {

        IWrapper<ErrorCollectData> errorCollectDataWrapper = WrapperBuilder.create(ErrorCollectData.class).in(ErrorCollectData::getErrorProofId ,errorProofIds);
        return   daoSupport.queryForBeanList(errorCollectDataWrapper);
    }

    @Override
    public List<ErrorProofDevice> queryErrorProofDeviceByDeviceId(String deviceId) {
      return  daoSupport.queryForBeanList( WrapperBuilder.create(ErrorProofDevice.class).eq(ErrorProofDevice::getDeviceId,deviceId)) ;
    }

    @Override
    public CoDevice queryByDeviceId(String deviceId) {
        CoDevice coDevice = daoSupport.find(deviceId, CoDevice.class);
        return  coDevice;

    }

    @Override
    public void insertQmInspectInfo(List<CoDeviceCheckoutInfo> coDeviceCheckoutInfos) {
        daoSupport.insertBatch(coDeviceCheckoutInfos);
    }

    @Override
    public void insertRbQcInfoLogList(List<RbQcInfoLog> rbQcInfoLogList) {
        daoSupport.insertBatch(rbQcInfoLogList);

    }

    @Override
    public List<CoDeviceCheckoutInfo> queryCoDeviceCheckoutInfo(String deviceId) {


        return  daoSupport.queryForBeanList( WrapperBuilder.create(CoDeviceCheckoutInfo.class).eq(CoDeviceCheckoutInfo::getCdciDeviceId, deviceId).eq(CoDeviceCheckoutInfo::getCdciPlanType, "5"));
    }

    @Override
    public List<RbQcInfoLog> queryRbQcInfoLogList(String id) {
        IWrapper<RbQcInfoLog> rbQcInfoLogIWrapper = WrapperBuilder.create(RbQcInfoLog.class).eq(RbQcInfoLog::getInspectinfoId, id);
       return  daoSupport.queryForBeanList(rbQcInfoLogIWrapper);
    }

    @Override
    public CoDeviceCheckoutInfo queryCoDeviceCheckoutInfoById(String id) {
        return daoSupport.find(id,CoDeviceCheckoutInfo.class);
    }

    @Override
    public void updatecoDeviceCheckoutInfo(CoDeviceCheckoutInfo coDeviceCheckoutInfo) {
         daoSupport.update(coDeviceCheckoutInfo);
    }

    @Override
    public void updateRbQcInfoLogList(List<RbQcInfoLog> rbQcInfoLogList) {
      daoSupport.updateBatch(rbQcInfoLogList);
    }


}
