package com.dao;


import com.dto.ResourceDto;
import com.model.CloudAccount;
import com.model.CostRecord;
import com.model.Resource;

import java.util.List;

public interface AnalystDao {

    boolean addCloudAccount(CloudAccount account);

    List<ResourceDto> getAllResources(); // takes nothing, gives back all resources

    boolean addResources(Resource resource);

    boolean tagResources(long resource_id,long team_id);

    boolean addCostRecord(CostRecord record);

}
