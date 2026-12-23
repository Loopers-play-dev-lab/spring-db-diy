# 트랜잭션 추상화 TODO

- [x] `TransactionManager` 인터페이스 추가
- [x] `TransactionStatus` 타입 추가
- [x] `JdbcConnectionHolder` 추가
- [x] `JdbcTransactionManager` 구현
- [x] 트랜잭션 예외를 `TransactionException`으로 감싸기
- [x] 롤백 실패 커넥션 폐기 및 풀 재보충
- [x] `TransactionContextDataSource`가 holder 또는 풀에서 커넥션 제공
- [x] `TransactionContextDataSource`가 트랜잭션 커넥션의 `close()`를 막음
- [x] `JdbcConfig`에서 중재 DataSource를 `JdbcTemplate`과 매니저에 연결
- [ ] `TransactionTemplate`의 반환값 있는 `execute` 구현
- [ ] `TransactionTemplate`의 `executeWithoutResult` 구현
- [ ] `MemberService`에서 JDBC 의존성 제거 및 `TransactionTemplate` 사용
- [ ] 이체 성공 및 롤백 테스트 추가
