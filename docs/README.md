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
        Jdbc --> DS[DataSource<br/>구현: TransactionContextDataSource]
        JdbcTM --> DS
        DS --> Holder
        DS --> Pool[PooledDataSource]
        Pool --> DB[(H2 Database)]
    end
```

- `MemberService`: 이체 로직을 실행하고 `TransactionTemplate`을 사용한다.
- `TransactionTemplate`: 트랜잭션 시작·완료 흐름을 감싸고 비즈니스 작업을 실행한다.
- `TransactionManager`: 트랜잭션 시작, 커밋, 롤백 기능을 추상화한다.
- `JdbcTransactionManager`: JDBC 커넥션으로 `TransactionManager`를 구현한다.
- `TransactionStatus`: 시작된 트랜잭션을 가리키며 커밋·롤백에 전달된다.
- `JdbcConnectionHolder`: 현재 트랜잭션 커넥션을 보관한다.
- `TransactionContextDataSource`: holder에 커넥션이 있으면 이를 감싼 연결을 제공하고, 없으면 풀에서 빌린다. 트랜잭션 연결의 `close()`는 실제 커넥션에 전달하지 않는다. 폐기는 풀 DataSource에 위임한다.
- `MemberRepository`: 회원 데이터를 조회하고 변경한다.
- `NamedParameterJdbcTemplate`: 이름 파라미터 SQL을 JDBC 파라미터로 변환한다.
- `JdbcTemplate`: SQL을 실행하며 `DataSource`만 사용한다. 코드는 변경하지 않는다.
- `DataSource` / `PooledDataSource`: DB 커넥션을 제공하고 풀에서 관리한다.
- `H2 Database`: 회원 데이터를 저장한다.

`JdbcConfig`는 `PooledDataSource`를 `TransactionContextDataSource`로 감싸고, 중재자를 유일한 `DataSource` 빈으로 등록한다. `JdbcTemplate`과 `JdbcTransactionManager`는 같은 빈을 주입받는다. 트랜잭션 시작 시 holder가 비어 있으므로 매니저는 풀 커넥션을 빌려 holder에 바인딩하고, 이후 저장소 SQL은 같은 커넥션을 사용한다.
