package testapp;

import minispring.Component;

@Component
public class UserService {
    public String getUserName() {
        return "Test User";
    }
}