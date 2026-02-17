package minispring;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.*;

public class MiniApplicationContext {
    private Map<Class<?>, Object> beans = new HashMap<>();

    public MiniApplicationContext(String basePackage) throws Exception {
        List<Class<?>> classes = scanClasses(basePackage);

        for (Class<?> clazz : classes) {
            if (clazz.isAnnotationPresent(Component.class)) {
                Object instance = clazz.getDeclaredConstructor().newInstance();
                beans.put(clazz, instance);
            }
        }

        for (Object bean : beans.values()) {
            injectDependencies(bean);
        }

        for (Object bean : beans.values()) {
            if (bean instanceof InitializingBean) {
                ((InitializingBean) bean).afterPropertiesSet();
            }
        }
    }

    public <T> T getBean(Class<T> type) {
        return type.cast(beans.get(type));
    }

    private List<Class<?>> scanClasses(String basePackage) throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        String path = basePackage.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL resource = classLoader.getResource(path);

        if (resource == null) {
            return classes;
        }

        File directory = new File(resource.toURI());
        if (directory.exists()) {
            scanDirectory(directory, basePackage, classes);
        }

        return classes;
    }

    private void scanDirectory(File directory, String packageName, List<Class<?>> classes) throws Exception {
        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName(), classes);
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + '.' + file.getName().replace(".class", "");
                Class<?> clazz = Class.forName(className);
                classes.add(clazz);
            }
        }
    }

    private void injectDependencies(Object bean) throws Exception {
        Class<?> clazz = bean.getClass();

        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowired.class)) {
                Object dependency = beans.get(field.getType());

                if (dependency != null) {
                    field.setAccessible(true);
                    field.set(bean, dependency);
                }
            }
        }
    }
}