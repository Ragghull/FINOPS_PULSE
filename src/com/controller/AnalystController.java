package com.controller;

import com.dao.AnalystDao;
import com.dao.impl.AnalystDaoImpl;
import com.dto.ResourceDto;
import com.exception.InvalidInputException;
import com.model.CloudAccount;
import com.model.Resource;

import java.util.List;
import java.util.Scanner;

public class AnalystController {

    AnalystDao analystDao = new AnalystDaoImpl();
    Scanner sc = new Scanner(System.in);

    public void process() {
        while (true) {                               // repeat until logout
            IO.println("------ ANALYST MENU ------");
            IO.println("1. Add cloud account");
            IO.println("2. Fetch all Resources");
            IO.println("3. Add new Resource");
            IO.println("4. Tag Resource to a Team");
            IO.println("0. Logout");
            String choice = sc.nextLine().trim();    // text, so letters don't crash it
            if (choice.equals("0")) break;

            try {
                switch (choice) {
                    case "1" -> addCloudAccount();
                    case "2" -> getAllResources();
                    case "3" -> addResources();
                    case "4" -> tagResources();
                    default -> IO.println("Invalid choice");
                }
            } catch (InvalidInputException e) {      // one catch for every option
                IO.println(e.getMessage());
            } catch (NumberFormatException e) {      // runs when parseLong gets text like "abc"
                IO.println("check the data type");
            }
        }
    }

    private void addCloudAccount() {
        IO.println("Provider (AWS / AZURE / GCP)");
        String provider = sc.nextLine().trim().toUpperCase();
        IO.println("Account name");
        String accountName = sc.nextLine().trim();

        CloudAccount account = new CloudAccount(0, provider, accountName);
        if (analystDao.addCloudAccount(account)) {
            IO.println("Cloud account added");
        } else {
            IO.println("Cloud account not added");
        }
    }

    private void getAllResources() {
        List<ResourceDto> resources = analystDao.getAllResources(); // asks the DAO for the list

        if (resources.isEmpty()) {              // no rows came back
            IO.println("No resources found");
        }
        for (ResourceDto r : resources) {       // takes one resource at a time from the list
            IO.println(r);                      // the record's own toString() prints all 5 values
        }
    }

    private void addResources()
    {
        IO.println("resource_type (VM / DATABASE / STORAGE)");
        String resource_type = sc.nextLine().trim().toUpperCase();
        IO.println("Resource name");
        String resourceName = sc.nextLine().trim();
        IO.println("Cloud Account id");
        long cloud_account_id = Long.parseLong(sc.nextLine().trim());

        CloudAccount account = new CloudAccount();   // empty account object
        account.setId(cloud_account_id);             // only the id is needed

        Resource resource = new Resource(0, resourceName, resource_type, account, null);
        if (analystDao.addResources(resource)) {
            IO.println("Resources are added successfully");
        } else {
            IO.println("Resources are failed to be added");
        }
    }


    private void tagResources()
    {
        IO.println("Resource id");
        long resourceId = Long.parseLong(sc.nextLine().trim());
        IO.println("Team id");
        long teamId = Long.parseLong(sc.nextLine().trim());   // text to number

        if (analystDao.tagResources(resourceId, teamId)) {
            IO.println("Resource tagged");
        } else {
            IO.println("Resource not tagged");
        }
    }
}
