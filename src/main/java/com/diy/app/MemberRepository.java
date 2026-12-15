package com.diy.app;

import java.util.List;
import java.util.Optional;

public interface MemberRepository {
    Member save(Member member);

    List<Member> findAll();

    Optional<Member> findById(String memberId);

    void update(Member member);

    void delete(String memberId);
}
