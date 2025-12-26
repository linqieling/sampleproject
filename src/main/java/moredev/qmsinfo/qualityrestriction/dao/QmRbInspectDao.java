package moredev.qmsinfo.qualityrestriction.dao;

import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.devicemanagementsystem.equipmentmaintenance.devicecheckoutinfo.model.entity.CoDeviceCheckoutInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.ErrorCollectData;
import moredev.qmsinfo.qualityrestriction.model.entity.ErrorProofDevice;
import moredev.qmsinfo.qualityrestriction.model.entity.ErrorProofSample;
import moredev.qmsinfo.qualityrestriction.model.entity.RbQcInfoLog;


import java.util.List;

/**
 * @ClassName QmRbInspectDao
 * @Description TODO
 * @Author wy
 * @Date 2024/5/31 9:34
 * @Version 1.0
 */
public interface QmRbInspectDao {
    List<ErrorProofSample> queryErrorProofSample(List<String> collectErrorProofId);
    List<ErrorCollectData> queryErrorCollectData(List<String> collectErrorProofId);

    List<ErrorProofDevice> queryErrorProofDeviceByDeviceId(String deviceId);

    CoDevice queryByDeviceId(String DeviceId);

    void insertQmInspectInfo(List<CoDeviceCheckoutInfo> coDeviceCheckoutInfos);

    void insertRbQcInfoLogList(List<RbQcInfoLog> rbQcInfoLogList);

    List<CoDeviceCheckoutInfo> queryCoDeviceCheckoutInfo(String deviceId);


    List<RbQcInfoLog> queryRbQcInfoLogList(String id);

    CoDeviceCheckoutInfo queryCoDeviceCheckoutInfoById(String id);

    void updatecoDeviceCheckoutInfo(CoDeviceCheckoutInfo coDeviceCheckoutInfo);

    void updateRbQcInfoLogList(List<RbQcInfoLog> rbQcInfoLogList);
}
