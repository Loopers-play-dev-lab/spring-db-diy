package com.diy.framework.beans.factory.config;

/**
 * 컨테이너가 빈을 만든 직후에 끼어들 수 있는 확장 지점.
 * 반환한 객체가 원래 빈 대신 컨테이너에 등록된다.
 */
public interface BeanPostProcessor {

    Object postProcessAfterInitialization(Object bean, String beanName);
}
