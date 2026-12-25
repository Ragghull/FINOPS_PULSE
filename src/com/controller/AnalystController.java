package com.controller;

import com.dao.AnalystDao;
import com.dao.impl.AnalystDaoImpl;
import com.exception.InvalidInputException;
import com.model.CloudAccount;

import java.util.Scanner;

public class AnalystController {

    AnalystDao analystDao = new AnalystDaoImpl();
    Scanner sc = new Scanner(System.in);

    public void process() {
        while (true) {                               // repeat until logout
            IO.println("------ ANALYST MENU ------");
            IO.println("1. Add cloud account");
            IO.println("0. Logout");
            String choice = sc.nextLine().trim();    // text, so letters don't crash it
            if (choice.equals("0")) break;

            try {
                switch (choice) {
                    case "1" -> addCloudAccount();
                    default -> IO.println("Invalid choice");
                }
            } catch (InvalidInputException e) {      // one catch for every option
                IO.println(e.getMessage());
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
}