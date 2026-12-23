# 롤백 실패 처리

1. 롤백 실패를 원인으로 `TransactionException`을 던진다.
2. holder에서 해당 커넥션을 해제하고, `autoCommit`을 복구하지 않는다.
3. 커넥션을 풀에 반환하지 않고 폐기한다.
4. 풀은 폐기된 연결 수를 줄이고, 이후 대여 요청에서 최대 풀 크기까지 새 연결을 보충한다.
5. 폐기 자체도 실패하면 그 예외를 `TransactionException`에 suppressed 예외로 남긴다.
