package minispring;

import org.junit.jupiter.api.Test;
import testapp.*;
import static org.junit.jupiter.api.Assertions.*;

class MiniApplicationContextTest {

    @Test
    void shouldLoadContext() throws Exception {
        MiniApplicationContext context = new MiniApplicationContext("testapp");
        assertNotNull(context);
    }

    @Test
    void shouldGetBean() throws Exception {
        MiniApplicationContext context = new MiniApplicationContext("testapp");
        UserService service = context.getBean(UserService.class);

        assertNotNull(service);
        assertEquals("Test User", service.getUserName());
    }

    @Test
    void shouldInjectDependencies() throws Exception {
        MiniApplicationContext context = new MiniApplicationContext("testapp");
        UserController controller = context.getBean(UserController.class);

        assertNotNull(controller);
        assertNotNull(controller.getUserService());
        assertEquals("Test User", controller.getUserService().getUserName());
    }

    @Test
    void shouldCallAfterPropertiesSet() throws Exception {
        MiniApplicationContext context = new MiniApplicationContext("testapp");
        UserController controller = context.getBean(UserController.class);

        assertNotNull(controller.getInitMessage());
        assertEquals("Controller Initialized with user: Test User",
                controller.getInitMessage());
    }
}