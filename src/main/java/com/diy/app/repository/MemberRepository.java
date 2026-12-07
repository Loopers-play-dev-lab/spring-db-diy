package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class MemberRepository {

    private static final String insertSQL = "insert into member(member_id, money) values (?, ?)";
    private static final String findByIdSQL = "select * from member where member_id = ?";
    private static final String updateSQL = "update member set money = ? where member_id = ?";
    private static final String deleteSQL = "delete from member where member_id = ?";

    public MemberRepository(Connection connection) {
        this.connection = connection;
    }

    private final Connection connection;

    public Member save(Member member) {
        try (PreparedStatement ps = connection.prepareStatement(insertSQL)) {
            ps.setString(1, member.getMemberId());
            ps.setInt(2, member.getMoney());
            int updatedRowCount = ps.executeUpdate();
            if(updatedRowCount != 1) {
                throw new IllegalStateException("저장 중 에러 발생");
            }
            return member;
        } catch (SQLException e) {
            throw new IllegalStateException("저장 중 에러 발생: ", e);
        }
    }

    public Member findById(String memberId) {
        try (PreparedStatement ps = connection.prepareStatement(findByIdSQL)) {
            ps.setString(1, memberId);
            ResultSet resultSet = ps.executeQuery();
            Member member = new Member();
            while(resultSet.next()){
                member.setMemberId(resultSet.getString("member_id"));
                member.setMoney(resultSet.getInt("money"));
            }
            return member;
        } catch (SQLException e) {
            throw new IllegalStateException("저장 중 에러 발생: ", e);
        }
    }

    public void update(String memberId, int money) {
        try (PreparedStatement ps = connection.prepareStatement(updateSQL)) {
            ps.setInt(1, money);
            ps.setString(2, memberId);
            int updatedRowCount = ps.executeUpdate();
            if(updatedRowCount != 1) {
                throw new IllegalStateException("수정 중 에러 발생");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("수정 중 에러 발생: ", e);
        }
    }

    public void delete(String memberId) {
        try (PreparedStatement ps = connection.prepareStatement(deleteSQL)) {
            ps.setString(1, memberId);
            int deletedRowCount = ps.executeUpdate();
            if(deletedRowCount != 1) {
                throw new IllegalStateException("삭제 중 에러 발생");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("삭제 중 에러 발생: ", e);
        }
    }

}
