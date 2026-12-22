package com.diy.framework.jdbc.core;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.ConnectionPool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NamedParameterJdbcTemplate {

    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(String sql, Map<String, ?> paramMap) {
        Map<String, List<Integer>> indexMap = new HashMap<>();
        String parsedSql = parse(sql, indexMap);
        return jdbcTemplate.update(parsedSql, values(indexMap, paramMap));

    }

    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        Map<String, List<Integer>> indexMap = new HashMap<>();
        String parsedSql = parse(sql, indexMap);
        return jdbcTemplate.query(parsedSql, rowMapper, values(indexMap, paramMap));
    }

    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {

        Map<String, List<Integer>> indexMap = new HashMap<>();
        String parsedSql = parse(sql, indexMap);
        return jdbcTemplate.queryForObject(parsedSql, rowMapper, values(indexMap, paramMap));
    }

    private Object[] values(Map<String, List<Integer>> indexMap, Map<String, ?> paramMap) {
        int count = indexMap.values().stream().mapToInt(List::size).sum();
        Object[] values = new Object[count];
        for (Map.Entry<String, List<Integer>> entry : indexMap.entrySet()) {
            for (int index : entry.getValue()) {
                values[index - 1] = paramMap.get(entry.getKey());
            }
        }
        return values;
    }

    private String parse(String query, Map indexMap) {
        int length=query.length();
        StringBuffer parsedQuery=new StringBuffer(length);
        boolean inSingleQuote=false;
        boolean inDoubleQuote=false;
        int index=1;

        for (int i=0; i<length; i++) {
            char c=query.charAt(i);
            if (inSingleQuote) {
                if (c=='\'') {
                    inSingleQuote=false;
                }
            } else if (inDoubleQuote) {
                if (c=='"') {
                    inDoubleQuote=false;
                }
            } else {
                if (c=='\'') {
                    inSingleQuote=true;
                } else if (c=='"') {
                    inDoubleQuote=true;
                } else if (c==':' && i+1<length && Character.isJavaIdentifierStart(query.charAt(i+1))) {
                    int j=i+2;
                    while (j<length && Character.isJavaIdentifierPart(query.charAt(j))) {
                        j++;
                    }
                    String name=query.substring(i+1, j);
                    c='?';
                    i+=name.length();

                    List indexList=(List)indexMap.get(name);
                    if (indexList==null) {
                        indexList=new ArrayList();
                        indexMap.put(name, indexList);
                    }
                    indexList.add(index);

                    index++;
                }
            }
            parsedQuery.append(c);
        }

        return parsedQuery.toString();
    }
}
