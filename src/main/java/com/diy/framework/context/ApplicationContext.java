package com.diy.framework.context;

import com.diy.framework.beans.factory.AnnotatedGenericBeanDefinition;
import com.diy.framework.beans.factory.BeanDefinition;
import com.diy.framework.beans.factory.BeanFactory;
import com.diy.framework.beans.factory.BeanScanner;
import com.diy.framework.beans.factory.ConfigurationClassBeanDefinition;
import com.diy.framework.beans.factory.config.BeanPostProcessor;
import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 아주 단순한 DI 컨테이너.
 * <p>
 * 이 강의의 주제는 데이터 접근이지 컨테이너가 아니므로, 필요한 만큼만 미리 만들어두었다.
 * 하는 일은 세 가지다.
 * <ol>
 *     <li>{@code @Component} 클래스와 그 안의 {@code @Bean} 메서드를 찾아 정의로 등록한다</li>
 *     <li>생성자 파라미터 타입에 맞는 빈을 먼저 만들어 넣어준다(의존관계 주입)</li>
 *     <li>타입이나 이름으로 빈을 꺼내준다</li>
 * </ol>
 * 빈을 만든 뒤에는 등록된 {@link BeanPostProcessor} 에게 넘겨 후처리(프록시로 바꾸기 등)를 맡긴다.
 * 싱글턴 스코프만 지원하고 순환 참조는 처리하지 않는다.
 */
public class ApplicationContext implements BeanFactory {

    private final String[] basePackages;
    private final List<BeanDefinition> beanDefinitions = new ArrayList<>();
    private final Map<String, Object> beans = new HashMap<>();
    private final Map<Class<?>, Set<String>> beanNamesByType = new LinkedHashMap<>();
    private final List<BeanPostProcessor> beanPostProcessors = new ArrayList<>();

    public ApplicationContext(final String... basePackages) {
        this.basePackages = basePackages;
    }

    public void initialize() {
        final BeanScanner scanner = new BeanScanner(basePackages);
        scanner.scanTypesAnnotatedWith(Component.class).forEach(this::registerBeanDefinition);

        registerBeanPostProcessors();
        createBeans();
    }

    @Override
    public Object getBean(final String name) {
        return beans.get(name);
    }

    @Override
    public <T> T getBean(final Class<T> requiredType) {
        final Set<String> names = beanNamesByType.getOrDefault(requiredType, Set.of());

        if (names.isEmpty()) {
            throw new IllegalStateException("빈을 찾을 수 없습니다. type=" + requiredType.getName());
        }

        if (names.size() > 1) {
            throw new IllegalStateException("같은 타입의 빈이 여러 개입니다. type=" + requiredType.getName()
                    + ", beans=" + String.join(", ", names));
        }

        return requiredType.cast(beans.get(names.iterator().next()));
    }

    @Override
    public <T> Map<String, T> getBeansOfType(final Class<T> type) {
        final Map<String, T> result = new LinkedHashMap<>();

        beanNamesByType.getOrDefault(type, Set.of())
                .forEach(name -> result.put(name, type.cast(beans.get(name))));

        return result;
    }

    private void registerBeanDefinition(final Class<?> beanClass) {
        beanDefinitions.add(new AnnotatedGenericBeanDefinition(beanClass));

        Arrays.stream(beanClass.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Bean.class))
                .forEach(method -> beanDefinitions.add(new ConfigurationClassBeanDefinition(method, beanClass.getSimpleName())));
    }

    /** 후처리기는 다른 빈보다 먼저 만들어 두어야 이후에 만드는 빈에 적용할 수 있다. */
    private void registerBeanPostProcessors() {
        beanDefinitions.stream()
                .filter(beanDefinition -> BeanPostProcessor.class.isAssignableFrom(beanDefinition.getBeanClass()))
                .toList()
                .forEach(beanDefinition -> {
                    final Object processor = isCreated(beanDefinition.getBeanName())
                            ? getBean(beanDefinition.getBeanName())
                            : createBean(beanDefinition);
                    beanPostProcessors.add((BeanPostProcessor) processor);
                });
    }

    private void createBeans() {
        beanDefinitions.forEach(beanDefinition -> {
            if (isCreated(beanDefinition.getBeanName())) {
                return;
            }

            createBean(beanDefinition);
        });
    }

    private Object createBean(final BeanDefinition beanDefinition) {
        final Executable factoryMethod = beanDefinition.getFactoryMethod();
        factoryMethod.setAccessible(true);

        try {
            final Object[] arguments = resolveArguments(beanDefinition.getArgumentTypes());
            final Object bean = postProcess(instantiate(beanDefinition, factoryMethod, arguments), beanDefinition.getBeanName());

            registerBean(beanDefinition.getBeanName(), bean);

            return bean;
        } catch (Exception e) {
            throw new IllegalStateException("빈을 만들 수 없습니다. name=" + beanDefinition.getBeanName(), e);
        }
    }

    private Object instantiate(final BeanDefinition beanDefinition, final Executable factoryMethod, final Object[] arguments) throws Exception {
        if (beanDefinition.getFactoryBeanName() == null) {
            return ((Constructor<?>) factoryMethod).newInstance(arguments);
        }

        return ((Method) factoryMethod).invoke(getFactoryBean(beanDefinition), arguments);
    }

    private Object postProcess(final Object bean, final String beanName) {
        Object result = bean;
        for (final BeanPostProcessor beanPostProcessor : beanPostProcessors) {
            result = beanPostProcessor.postProcessAfterInitialization(result, beanName);
        }
        return result;
    }

    private Object getFactoryBean(final BeanDefinition beanDefinition) {
        final String factoryBeanName = beanDefinition.getFactoryBeanName();

        if (isCreated(factoryBeanName)) {
            return getBean(factoryBeanName);
        }

        return createBean(findByName(factoryBeanName));
    }

    private Object[] resolveArguments(final List<Class<?>> argumentTypes) {
        return argumentTypes.stream()
                .map(this::findByType)
                .map(beanDefinition -> isCreated(beanDefinition.getBeanName())
                        ? getBean(beanDefinition.getBeanName())
                        : createBean(beanDefinition))
                .toArray();
    }

    /**
     * 정확히 같은 타입을 먼저 찾고, 없으면 대입 가능한 타입을 찾는다.
     * 인터페이스로 주입받을 수 있게 하려면 두 번째 단계가 필요하다.
     */
    private BeanDefinition findByType(final Class<?> requiredType) {
        final List<BeanDefinition> exact = beanDefinitions.stream()
                .filter(beanDefinition -> beanDefinition.getBeanClass().equals(requiredType))
                .toList();

        if (exact.size() == 1) {
            return exact.get(0);
        }

        final List<BeanDefinition> assignable = beanDefinitions.stream()
                .filter(beanDefinition -> requiredType.isAssignableFrom(beanDefinition.getBeanClass()))
                .toList();

        if (assignable.isEmpty()) {
            throw new IllegalStateException("주입할 빈을 찾을 수 없습니다. type=" + requiredType.getName());
        }

        if (assignable.size() > 1) {
            throw new IllegalStateException("주입할 빈이 여러 개입니다. type=" + requiredType.getName());
        }

        return assignable.get(0);
    }

    private BeanDefinition findByName(final String beanName) {
        return beanDefinitions.stream()
                .filter(beanDefinition -> beanDefinition.getBeanName().equals(beanName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("빈 정의를 찾을 수 없습니다. name=" + beanName));
    }

    private boolean isCreated(final String beanName) {
        return beans.containsKey(beanName);
    }

    private void registerBean(final String beanName, final Object bean) {
        beans.put(beanName, bean);

        collectTypes(bean.getClass())
                .forEach(type -> beanNamesByType.computeIfAbsent(type, key -> new HashSet<>()).add(beanName));
    }

    /** 빈을 상위 클래스와 인터페이스로도 찾을 수 있도록 전부 모아둔다. */
    private Set<Class<?>> collectTypes(final Class<?> beanClass) {
        final Set<Class<?>> types = new HashSet<>();

        Class<?> current = beanClass;
        while (current != null) {
            types.add(current);
            types.addAll(List.of(current.getInterfaces()));
            current = current.getSuperclass();
        }

        return types;
    }
}
