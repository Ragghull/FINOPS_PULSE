package com.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CloudAccountTest {

    @Test
    void providerIsSaved() {
        CloudAccount account = new CloudAccount(1, "AWS", "my-account");  // prepare
        String result = account.getProvider();                            // do
        assertEquals("AWS", result);
    }
}
