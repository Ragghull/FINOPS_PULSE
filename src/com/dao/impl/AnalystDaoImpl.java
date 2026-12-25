package com.dao.impl;

import com.dao.AnalystDao;
import com.exception.InvalidInputException;
import com.model.CloudAccount;
import com.repository.AnalystRepository;

import java.util.List;


public class AnalystDaoImpl implements AnalystDao {

    AnalystRepository analystRepository = new AnalystRepository();

    @Override
    public boolean addCloudAccount(CloudAccount account)
    {
        if (!List.of("AWS", "AZURE", "GCP").contains(account.getProvider())) {
            throw new InvalidInputException("Provider must be AWS, AZURE or GCP");
        }
        if (account.getAccountName().isBlank()) {
            throw new InvalidInputException("Account name cannot be empty");
        }
        return analystRepository.addCloudAccount(account);
    }
}
