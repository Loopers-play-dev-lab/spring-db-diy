package com.diy.framework.tx.annotation;

public enum Propagation {

    REQUIRED, // 있으면 참여, 없으면 새로 시작
    REQUIRES_NEW // 항상 새로 시작
}
