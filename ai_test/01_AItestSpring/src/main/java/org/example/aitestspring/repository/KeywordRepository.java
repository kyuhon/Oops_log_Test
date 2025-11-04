package org.example.aitestspring.repository;

import org.example.aitestspring.dto.Keyword;
import org.example.aitestspring.mapper.KeywordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class KeywordRepository {

    @Autowired
    private KeywordMapper keywordMapper;

    // 키워드 문자열 리스트만 반환
    public List<String> findAllKeywords() {
        return keywordMapper.findAll().stream()
                .map(Keyword::getKeyword)
                .collect(Collectors.toList());
    }
}
