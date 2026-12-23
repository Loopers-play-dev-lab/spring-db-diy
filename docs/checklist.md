# 트랜잭션 추상화 TODO

- [x] `TransactionManager` 인터페이스 추가
- [x] `TransactionStatus` 타입 추가
- [x] `JdbcConnectionHolder` 추가
- [ ] `JdbcTransactionManager` 구현
- [ ] `JdbcTemplate`이 트랜잭션 커넥션 재사용
- [ ] `TransactionTemplate`의 반환값 있는 `execute` 구현
- [ ] `TransactionTemplate`의 `executeWithoutResult` 구현
- [ ] `MemberService`에서 JDBC 의존성 제거 및 `TransactionTemplate` 사용
- [ ] 이체 성공 및 롤백 테스트 추가
