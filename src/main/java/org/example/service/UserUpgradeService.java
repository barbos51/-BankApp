package org.example.service;

import org.example.models.User;

public interface UserUpgradeService {
    void checkAndUpgrade(User user);
}
