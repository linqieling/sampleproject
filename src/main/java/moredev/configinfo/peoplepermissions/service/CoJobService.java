package moredev.configinfo.peoplepermissions.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface CoJobService {

	int getExistByJobName(String jobName, String dataAuth,String id);

	Response getCoJobInfoList(Map<String, Object> map);

	Response addCoJobInfo(Map<String, Object> map);

	Response deleteCoJobInfo(Map<String, Object> map);

	Response getNotInstructionSetTree(Map<String, Object> map);

	Response getInstructionSetSelectTree(Map<String, Object> map);

	Response getCoJobInfoListCount(Map<String, Object> map);

	Response addConfigurePowerTree(Map<String, Object> map);

	Response deleteConfigurePowerTree(Map<String, Object> map);

	Response getInstructionSetTreeCount(Map<String, Object> map);


}
