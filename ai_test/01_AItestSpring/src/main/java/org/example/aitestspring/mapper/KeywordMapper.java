package org.example.aitestspring.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.example.aitestspring.dto.Keyword;

import java.util.List;

@Mapper
public interface KeywordMapper {
    List<Keyword> findAll();
}
