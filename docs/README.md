# 트랜잭션 추상화

```mermaid
flowchart TD
    subgraph 목표 구조
        Service[MemberService] --> Template[TransactionTemplate]
        Template -->|의존| TM[TransactionManager<br/>인터페이스]
        Service --> Repository[MemberRepository]
        TM -. 구현 .-> JdbcTM[JdbcTransactionManager]
        JdbcTM --> Status[TransactionStatus]
        JdbcTM --> Holder[JdbcConnectionHolder<br/>트랜잭션 커넥션 보관]
        Repository --> Named[NamedParameterJdbcTemplate]
        Named --> Jdbc[JdbcTemplate]
        Jdbc --> Holder
        Holder --> DS[DataSource]
        DS --> Pool[PooledDataSource]
        Pool --> DB[(H2 Database)]
    end
```

- `MemberService`: 이체 로직을 실행하고 `TransactionTemplate`을 사용한다.
- `TransactionTemplate`: 트랜잭션 시작·완료 흐름을 감싸고 비즈니스 작업을 실행한다.
- `TransactionManager`: 트랜잭션 시작, 커밋, 롤백 기능을 추상화한다.
- `JdbcTransactionManager`: JDBC 커넥션으로 `TransactionManager`를 구현한다.
- `TransactionStatus`: 시작된 트랜잭션을 가리키며 커밋·롤백에 전달된다.
- `JdbcConnectionHolder`: 트랜잭션 커넥션을 보관해 `JdbcTemplate`과 공유한다.
- `MemberRepository`: 회원 데이터를 조회하고 변경한다.
- `NamedParameterJdbcTemplate`: 이름 파라미터 SQL을 JDBC 파라미터로 변환한다.
- `JdbcTemplate`: SQL을 실행하고 커넥션 사용을 처리한다.
- `DataSource` / `PooledDataSource`: DB 커넥션을 제공하고 풀에서 관리한다.
- `H2 Database`: 회원 데이터를 저장한다.
