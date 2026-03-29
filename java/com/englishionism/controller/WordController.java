package com.englishionism.controller;

import com.englishionism.dto.response.Response;
import com.englishionism.entity.Word;
import com.englishionism.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
import java.util.Locale;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 单词控制器
 */
@Controller
@RequestMapping("/word")
public class WordController {
    
    // 单词管理页面路径
    private static final String WORD_MANAGEMENT_PAGE = "admin/word_management";

    @Autowired
    private WordService wordService;

    /**
     * 单词学习首页
     */
    @GetMapping("")
    public String wordHome() {
        return "redirect:/word/list";
    }


    /**
     * 单词列表页面 - 展示所有单词数据
     */
    @GetMapping("/detail")
    public String wordListPage(Model model, 
                             @RequestParam(required = false) String category,
                             @RequestParam(required = false) String level,
                             @RequestParam(required = false) String keyword) {
        List<Word> wordList;

        // 如果有任何筛选条件，调用搜索方法
        if (category != null && !category.isEmpty() || 
            level != null && !level.isEmpty() || 
            keyword != null && !keyword.isEmpty()) {
            // 这里调用搜索方法获取筛选后的单词列表
            Response<List<Word>> response = searchWords(keyword, category, level, 1, 100);
            wordList = response.getData() != null ? response.getData() : java.util.Collections.emptyList();
        } else {
            // 获取所有单词（限制数量以提高性能）
            wordList = wordService.getWordList(1, 100);
        }

        model.addAttribute("words", wordList);
        model.addAttribute("category", category);
        model.addAttribute("level", level);
        model.addAttribute("keyword", keyword);

        return "word/detail";
    }
    
    /**
     * 单词管理页面 (管理员) - 仅内部使用
     */
    @GetMapping("/admin")
    public String wordManagementPage(Model model) {
        // 获取所有单词类别用于筛选
        List<String> categories = Arrays.asList("常用", "基础", "进阶");
        model.addAttribute("categories", categories);
        
        // 获取初始单词数据
        List<Word> wordList = wordService.getWordList(1, 10);
        int total = wordService.getWordCount();
        int totalPages = (total + 10 - 1) / 10;
        
        model.addAttribute("wordList", wordList);
        model.addAttribute("page", 1);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("total", total);
        
        return WORD_MANAGEMENT_PAGE;
    }
    
    /**
     * 单词详情页面
     */
    @GetMapping("/detail/{id}")
    public String wordDetailPage(@PathVariable Long id, Model model) {
        Word word = wordService.getWordById(id);
        model.addAttribute("word", word);
        return "word/word_detail";
    }

    /**
     * 添加单词页面（管理员）
     */
    @GetMapping("/add")
    public String addWordPage() {
        return "admin/word_add";
    }

    /**
     * 编辑单词页面（管理员）
     */
    @GetMapping("/edit/{id}")
    public String editWordPage(@PathVariable Long id, Model model) {
        Word word = wordService.getWordById(id);
        model.addAttribute("word", word);
        return "admin/word_edit";
    }

    /**
     * 添加单词
     */
    @PostMapping("/add")
    @ResponseBody
    public Response<Boolean> addWord(Word word) {
        // 检查单词是否已存在
        if (wordService.getWordByWord(word.getWord()) != null) {
            return Response.fail(400, "单词已存在");
        }
        
        // 添加单词
        boolean success = wordService.addWord(word);
        return success ? Response.success(true) : Response.fail(400, "添加失败");
    }

    /**
     * 更新单词
     */
    @PostMapping("/update")
    @ResponseBody
    public Response<Boolean> updateWord(@RequestBody Word word) {
        boolean success = wordService.updateWord(word);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }

    /**
     * 删除单词
     */
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Response<Boolean> deleteWord(@PathVariable Long id) {
        boolean success = wordService.deleteWord(id);
        return success ? Response.success(true) : Response.fail(400, "删除失败");
    }
    
    /**
     * 批量删除单词
     */
    @PostMapping("/batchDelete")
    @ResponseBody
    public Response<Boolean> batchDeleteWords(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Response.fail(400, "请选择要删除的单词");
        }
        
        try {
            // 逐个删除单词
            for (Long id : ids) {
                wordService.deleteWord(id);
            }
            return Response.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return Response.fail(500, "批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 搜索单词 - 支持关键词、类别和级别筛选
     */
    @GetMapping("/search")
    @ResponseBody
    public Response<List<Word>> searchWords(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String level,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        
        List<Word> words;
        
        // 如果有关键词搜索，优先使用关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            words = wordService.searchWords(keyword);
            
            // 如果同时有类别或级别筛选，对搜索结果进行过滤
            if (words != null && (!words.isEmpty()) && (category != null || level != null)) {
                words = words.stream().filter(word -> {
                    boolean matchCategory = (category == null || category.trim().isEmpty() || 
                                           (word.getCategory() != null && word.getCategory().toLowerCase().contains(category.toLowerCase())));
                    boolean matchLevel = (level == null || level.trim().isEmpty() || 
                                        (word.getLevel() != null && word.getLevel().toLowerCase().contains(level.toLowerCase())));
                    return matchCategory && matchLevel;
                }).collect(java.util.stream.Collectors.toList());
            }
        } 
        // 如果只有类别筛选
        else if (category != null && !category.trim().isEmpty() && (level == null || level.trim().isEmpty())) {
            words = wordService.getWordsByCategory(category, page, pageSize);
        }
        // 如果同时有类别和级别筛选
        else if (category != null && !category.trim().isEmpty() && level != null && !level.trim().isEmpty()) {
            // 先获取类别单词，再过滤级别
            words = wordService.getWordsByCategory(category, page, pageSize);
            if (words != null && !words.isEmpty()) {
                words = words.stream().filter(word -> 
                    word.getLevel() != null && word.getLevel().toLowerCase().contains(level.toLowerCase())
                ).collect(java.util.stream.Collectors.toList());
            }
        }
        // 如果只有级别筛选
        else if (level != null && !level.trim().isEmpty()) {
            // 获取所有单词，然后过滤级别
            words = wordService.getAllWords();
            if (words != null && !words.isEmpty()) {
                words = words.stream().filter(word -> 
                    word.getLevel() != null && word.getLevel().toLowerCase().contains(level.toLowerCase())
                ).collect(java.util.stream.Collectors.toList());
            }
        }
        // 如果没有任何筛选条件
        else {
            words = wordService.getWordList(page, pageSize);
        }
        
        return Response.success(words);
    }
    
    /**
     * 导入单词 (从CSV文件)
     */
    @PostMapping("/import")
    @ResponseBody
    public Response<Map<String, Object>> importWords(@RequestParam("file") MultipartFile file) {
        try {
            // 验证文件类型
            if (!file.getOriginalFilename().endsWith(".csv")) {
                return Response.fail(400, "请上传CSV格式的文件");
            }
            
            // 调用服务层导入单词
            int importedCount = wordService.importWords(file);
            
            Map<String, Object> data = new HashMap<>();
            data.put("importedCount", importedCount);
            
            Response<Map<String, Object>> response = Response.success(data);
            response.setMessage("单词导入成功，共导入" + importedCount + "个单词");
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return Response.fail(500, "导入失败：" + e.getMessage());
        }
    }
    
    /**
     * 导出单词 (导出为CSV文件)
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportWords(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        try {
            // 获取要导出的单词列表
            List<Word> words;
            if (keyword != null && !keyword.trim().isEmpty()) {
                words = wordService.searchWords(keyword);
            } else if (category != null && !category.trim().isEmpty()) {
                words = wordService.getWordsByCategory(category, 1, Integer.MAX_VALUE);
            } else {
                words = wordService.getAllWords();
            }
            
            // 创建CSV内容
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
                
                // 写入BOM以支持Excel正确识别UTF-8编码
                writer.write("\ufeff");
                
                // 写入CSV表头
                writer.write("ID,单词,音标,释义,类别,使用频率");
                writer.newLine();
                
                // 写入单词数据
                for (Word word : words) {
                    writer.write(String.format(Locale.US, "%d,%s,%s,%s,%s,%s",
                            word.getId(),
                            escapeCsvField(word.getWord()),
                            escapeCsvField(word.getPhonetic()),
                            escapeCsvField(word.getMeaning()),
                            escapeCsvField(word.getCategory()),
                            word.getFrequency() != null ? word.getFrequency().toString() : ""));
                    writer.newLine();
                }
            }
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv; charset=utf-8"));
            headers.setContentDispositionFormData("attachment", 
                    "words_export_" + System.currentTimeMillis() + ".csv");
            headers.setContentLength(outputStream.size());
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            // 返回空响应或错误信息
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 转义CSV字段中的特殊字符
     */
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        if (field.contains(",") || field.contains("\n") || field.contains("\"")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    /**
     * 获取随机单词（用于游戏）
     */
    @GetMapping("/random")
    @ResponseBody
    public Response<List<Word>> getRandomWords(@RequestParam(defaultValue = "10") int count) {
        List<Word> words = wordService.getRandomWords(count);
        return Response.success(words);
    }

    /**
     * 更新单词学习统计
     */
    @PostMapping("/updateStats")
    @ResponseBody
    public Response<Boolean> updateWordStats(@RequestParam Long id, @RequestParam boolean correct) {
        boolean success = wordService.updateWordStats(id, correct);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }
}