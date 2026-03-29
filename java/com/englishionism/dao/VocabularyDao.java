package com.englishionism.dao;

import com.englishionism.entity.Vocabulary;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface VocabularyDao {
    @Insert("INSERT INTO vocabulary(english, chinese, definition, category, is_custom, added_date) " +
            "VALUES(#{english}, #{chinese}, #{definition}, #{category}, #{isCustom}, #{addedDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Vocabulary vocabulary);
}
