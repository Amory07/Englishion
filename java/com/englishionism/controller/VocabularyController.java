package com.englishionism.controller;

import com.englishionism.dto.response.Response;
import com.englishionism.entity.Vocabulary;
import com.englishionism.entity.Word;
import com.englishionism.service.VocabularyService;
import com.englishionism.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api.vocab")
public class VocabularyController {
    @Autowired
    private WordService wordService;

    @PostMapping("/add")
    public Response<Boolean> addVocab(@RequestBody Word word) {
        word.setCategory("custom");
        boolean success = wordService.addWord(word);
        return success ? Response.success(true) : Response.fail(400, "添加失败");
    }
}
