package com.diy.framework.tx;

/**
 * 커밋을 요청했지만 참여한 트랜잭션의 실패로 롤백된 경우 발생
 */
public class UnexpectedRollbackException extends RuntimeException {

    public UnexpectedRollbackException(String message) {
        super(message);
    }
}
