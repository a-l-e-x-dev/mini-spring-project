package testapp;

import minispring.*;

@Component
public class UserController implements InitializingBean {
    @Autowired
    private UserService userService;

    private String initMessage;

    public UserService getUserService() {
        return userService;
    }

    public String getInitMessage() {
        return initMessage;
    }

    @Override
    public void afterPropertiesSet() {
        initMessage = "Controller Initialized with user: " + userService.getUserName();
    }
}