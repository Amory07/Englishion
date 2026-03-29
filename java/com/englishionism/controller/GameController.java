package com.englishionism.controller;

import com.englishionism.dto.response.Response;
import com.englishionism.entity.Game;
import com.englishionism.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Random;

/**
 * 游戏控制器
 */
@Controller
@RequestMapping("/game")
public class GameController {

    @Autowired
    private GameService gameService;

    /**
     * 游戏列表页面 - 面向用户的游戏中心
     */
    @GetMapping("/list")
    public String gameList(Model model) {
        model.addAttribute("pageTitle", "英语学习游戏列表");
        return "game/game_list";
    }

    // 游戏大师页面
    @GetMapping("/wordmaster")
    public String wordMasterGame(Model model) {
        model.addAttribute("pageTitle", "游戏大师 - 英语猜词游戏");
        return "game/wordmaster";
    }

    // 词组接龙页面
    @GetMapping("/phrasechain")
    public String phraseChain(Model model) {
        model.addAttribute("pageTitle", "词组接龙 - 英语词汇游戏");
        return "game/phrasechain";
    }

    @GetMapping("/sentencefill")
    public String sentenceFill(Model model) {
        model.addAttribute("pageTitle", "句子填空 - 英语语法游戏");
        return "game/sentencefill";
    }
    
    @GetMapping("/phrasesolitaire")
    public String phrasesolitaire(Model model) {
        model.addAttribute("pageTitle", "词组接龙 - 英语词汇游戏");
        return "game/phrasesolitaire";
    }

    // 保存游戏分数API
    @PostMapping("/api/save-score")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveGameScore(
            @RequestParam String gameType,
            @RequestParam int score,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) int time) {
        
        // 记录日志（后续可以保存到数据库）
        System.out.println("保存游戏分数: " + gameType + ", 分数: " + score + ", 用户: " + username);
        
        // 构建响应
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "分数保存成功");
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(response);
    }
    
    // 获取游戏大师的单词数据API
    @GetMapping("/api/wordmaster/words")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getWordMasterWords(
            @RequestParam(defaultValue = "medium") String difficulty,
            @RequestParam(defaultValue = "10") int count) {
        
        // 模拟不同难度的单词数据
        Map<String, List<Map<String, String>>> difficultyWords = new HashMap<>();
        
        // 简单难度
        difficultyWords.put("easy", new ArrayList<Map<String, String>>() {
            {
                // 修复单词数据部分的Map.of()调用
                // 简单难度
                // 替换为:
                Map<String, String> word1 = new HashMap<>();
                word1.put("word", "apple");
                word1.put("hint", "一种红色或绿色的水果");
                add(word1);
                
                Map<String, String> word2 = new HashMap<>();
                word2.put("word", "book");
                word2.put("hint", "用来阅读的东西");
                add(word2);
                Map<String, String> word3 = new HashMap<>();
                word3.put("word", "cat");
                word3.put("hint", "一种常见的宠物");
                add(word3);

                Map<String, String> word4 = new HashMap<>();
                word4.put("word", "dog");
                word4.put("hint", "人类最好的朋友");
                add(word4);

                Map<String, String> word5 = new HashMap<>();
                word5.put("word", "tree");
                word5.put("hint", "有根、干和叶的植物");
                add(word5);
            }
        });
        
        // 中等难度
        difficultyWords.put("medium", new ArrayList<Map<String, String>>() {
            {
                // 中等难度
                // 替换为:
                Map<String, String> word1 = new HashMap<>();
                word1.put("word", "computer");
                word1.put("hint", "电子计算设备");
                add(word1);

                Map<String, String> word2 = new HashMap<>();
                word2.put("word", "mountain");
                word2.put("hint", "高大的自然地形");
                add(word2);
                Map<String, String> word3 = new HashMap<>();
                word3.put("word", "language");
                word3.put("hint", "交流的系统");
                add(word3);

                Map<String, String> word4 = new HashMap<>();
                word4.put("word", "umbrella");
                word4.put("hint", "防雨的工具");
                add(word4);

                Map<String, String> word5 = new HashMap<>();
                word5.put("word", "television");
                word5.put("hint", "观看节目的设备");
                add(word5);
            }
        });
        
        // 困难难度
        difficultyWords.put("hard", new ArrayList<Map<String, String>>() {
            {
                // 困难难度
                // 替换为:
                Map<String, String> word1 = new HashMap<>();
                word1.put("word", "serendipity");
                word1.put("hint", "意外发现美好事物");
                add(word1);

                Map<String, String> word2 = new HashMap<>();
                word2.put("word", "ephemeral");
                word2.put("hint", "短暂存在的");
                add(word2);
                Map<String, String> word3 = new HashMap<>();
                word3.put("word", "paradigm");
                word3.put("hint", "模式或范例");
                add(word3);

                Map<String, String> word4 = new HashMap<>();
                word4.put("word", "ubiquitous");
                word4.put("hint", "无处不在的");
                add(word4);
                Map<String, String> word5 = new HashMap<>();
                word5.put("word", "perennial");
                word5.put("hint", "多年生的");
                add(word5);
            }
        });
        
        // 获取对应难度的单词列表
        List<Map<String, String>> wordList = difficultyWords.getOrDefault(difficulty, difficultyWords.get("medium"));
        
        // 随机选择指定数量的单词
        Random random = new Random();
        List<Integer> selectedIndices = new ArrayList<>();
        
        while (selectedIndices.size() < Math.min(count, wordList.size())) {
            int index = random.nextInt(wordList.size());
            if (!selectedIndices.contains(index)) {
                selectedIndices.add(index);
            }
        }
        
        // 构建返回数据
        List<Map<String, Object>> words = new ArrayList<>();
        for (int index : selectedIndices) {
            Map<String, String> wordData = wordList.get(index);
            Map<String, Object> gameWord = new HashMap<>();
            gameWord.put("word", wordData.get("word"));
            gameWord.put("hint", wordData.get("hint"));
            gameWord.put("length", wordData.get("word").length());
            gameWord.put("difficulty", difficulty);
            words.add(gameWord);
        }
        
        return ResponseEntity.ok(words);
    }
    
    // 获取词组接龙的词组数据API
    @GetMapping("/api/phrasechain/phrases")
    @ResponseBody
    public ResponseEntity<List<String>> getPhraseChainPhrases() {
        // 模拟词组数据
        List<String> phrases = new ArrayList<String>() {
            {
                add("apple pie");
                add("pie chart");
                add("chart paper");
                add("paper plane");
                add("plane ticket");
                add("ticket office");
                add("office work");
                add("work hard");
                add("hard time");
                add("time management");
                add("management skills");
                add("skills development");
                add("development process");
                add("process improvement");
                add("improvement plan");
            }
        };
        
        return ResponseEntity.ok(phrases);
    }
    
    // 获取句子填空的句子数据API
    @GetMapping("/api/sentencefill/sentences")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getSentenceFillSentences(
            @RequestParam(defaultValue = "medium") String difficulty,
            @RequestParam(defaultValue = "10") int count) {
        
        // 模拟不同难度的句子数据
        Map<String, List<Map<String, Object>>> difficultySentences = new HashMap<>();
        
        // 简单难度
        difficultySentences.put("easy", new ArrayList<Map<String, Object>>() {
            {
                // 简单难度
                // 替换为:
                Map<String, Object> sentence1 = new HashMap<>();
                sentence1.put("sentence", "I want to ______ my English skills by practicing every day.");
                sentence1.put("blank", "improve");
                sentence1.put("options", List.of("improve", "increase", "develop", "grow"));
                sentence1.put("hint", "这个词表示\"提高\"或\"改进\"");
                add(sentence1);
                Map<String, Object> sentence2 = new HashMap<>();
                sentence2.put("sentence", "She always ______ to help others when they are in need.");
                sentence2.put("blank", "offers");
                sentence2.put("options", List.of("offers", "gives", "provides", "presents"));
                sentence2.put("hint", "这个词表示自愿提供帮助");
                add(sentence2);
                Map<String, Object> sentence3 = new HashMap<>();
                sentence3.put("sentence", "He ______ a lot of effort to finish the project on time.");
                sentence3.put("blank", "puts");
                sentence3.put("options", List.of("puts", "puts in", "puts effort", "puts time"));
                sentence3.put("hint", "这个词表示投入大量努力");
                add(sentence3);
                Map<String, Object> sentence4 = new HashMap<>();
                sentence4.put("sentence", "She ______ a lot of effort to finish the project on time.");
                sentence4.put("blank", "puts");
                sentence4.put("options", List.of("puts", "puts in", "puts effort", "puts time"));
                sentence4.put("hint", "这个词表示自愿提供帮助");
                add(sentence4);
            }
        });
        
        // 中等难度
        difficultySentences.put("medium", new ArrayList<Map<String, Object>>() {
            {
                Map<String, Object> sentence0 = new HashMap<>();
                sentence0.put("sentence", "The teacher ______ the students to study hard for the exam.");
                sentence0.put("blank", "encourages");
                sentence0.put("options", List.of("encourages", "suggests", "advises", "recommends"));
                sentence0.put("hint", "这个词表示给予信心或支持");
                add(sentence0);
                // 中等难度
                // 替换为:
                Map<String, Object> sentence1 = new HashMap<>();
                sentence1.put("sentence", "Reading books is a good way to ______ your vocabulary.");
                sentence1.put("blank", "expand");
                sentence1.put("options", List.of("expand", "extend", "increase", "enlarge"));
                sentence1.put("hint", "这个词表示使范围或数量变大");
                add(sentence1);
            }
        });
        
        // 困难难度
        difficultySentences.put("hard", new ArrayList<Map<String, Object>>() {
            {
                Map<String, Object> sentence1 = new HashMap<>();
                sentence1.put("sentence", "It's important to ______ a balance between work and rest.");
                sentence1.put("blank", "maintain");
                sentence1.put("options", List.of("maintain", "keep", "hold", "preserve"));
                sentence1.put("hint", "这个词表示保持某种状态");
                add(sentence1);
                
                Map<String, Object> sentence2 = new HashMap<>();
                sentence2.put("sentence", "The new technology will ______ the way we communicate.");
                sentence2.put("blank", "transform");
                sentence2.put("options", List.of("change", "alter", "transform", "modify"));
                sentence2.put("hint", "这个词表示彻底改变");
                add(sentence2);
            }
        });
        
        // 获取对应难度的句子列表
        List<Map<String, Object>> sentenceList = difficultySentences.getOrDefault(difficulty, difficultySentences.get("medium"));
        
        // 随机选择指定数量的句子
        Random random = new Random();
        List<Integer> selectedIndices = new ArrayList<>();
        
        while (selectedIndices.size() < Math.min(count, sentenceList.size())) {
            int index = random.nextInt(sentenceList.size());
            if (!selectedIndices.contains(index)) {
                selectedIndices.add(index);
            }
        }
        
        // 构建返回数据
        List<Map<String, Object>> result = new ArrayList<>();
        for (int index : selectedIndices) {
            result.add(sentenceList.get(index));
        }
        
        return ResponseEntity.ok(result);
    }
    
    // 获取游戏排行榜API
    @GetMapping("/api/leaderboard")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getLeaderboard(
            @RequestParam String gameType,
            @RequestParam(defaultValue = "10") int limit) {
        
        // 模拟排行榜数据
        List<Map<String, Object>> leaderboard = new ArrayList<>();
        
        for (int i = 1; i <= Math.min(limit, 10); i++) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("rank", i);
            entry.put("username", "Player" + i);
            entry.put("score", 1000 - (i * 50) + new Random().nextInt(50));
            entry.put("date", "2024-01-" + (10 + i));
            leaderboard.add(entry);
        }
        
        return ResponseEntity.ok(leaderboard);
    }
    
    // 检查词组是否有效（词组接龙游戏用）
    @GetMapping("/api/phrasechain/validate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> validatePhrase(
            @RequestParam String phrase,
            @RequestParam(required = false) String lastWord) {
        
        Map<String, Object> response = new HashMap<>();
        
        // 检查词组格式（至少包含两个单词）
        String[] words = phrase.split(" ");
        boolean isValid = words.length >= 2;
        
        // 检查是否以上一个单词结尾的单词开头
        if (isValid && lastWord != null && !lastWord.isEmpty()) {
            isValid = words[0].equalsIgnoreCase(lastWord);
        }
        
        response.put("valid", isValid);
        response.put("phrase", phrase);
        response.put("lastWord", words.length > 0 ? words[words.length - 1] : "");
        
        if (!isValid) {
            response.put("message", lastWord != null ? "词组必须以上一个单词开头" : "词组至少包含两个单词");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 游戏学习首页
     */
    @GetMapping("")
    public String gameHome() {
        return "redirect:/game/list";
    }
    
    /**
     * 游戏列表页面的另一个URL路径，兼容game_list路径
     */
    @GetMapping("/game_list")
    public String gameListAlternative() {
        return "redirect:/game/list";
    }

    /**
     * 游戏详情页面
     */
    @GetMapping("/list/{id}")
    public String gameDetailPage(@PathVariable Long id, Model model) {
        Game game = gameService.getGameById(id);
        model.addAttribute("game", game);
        return "game/list";
    }

    /**
     * 开始游戏页面
     */
    @GetMapping("/play/{id}")
    public String playGamePage(@PathVariable Long id, Model model) {
        Game game = gameService.getGameById(id);
        model.addAttribute("game", game);
        return "game/play";
    }

    /**
     * 添加游戏页面（管理员）
     */
    @GetMapping("/add")
    public String addGamePage() {
        return "admin/game_add";
    }

    /**
     * 添加游戏
     */
    @PostMapping("/add")
    @ResponseBody
    public Response<Boolean> addGame(Game game) {
        boolean success = gameService.addGame(game);
        return success ? Response.success(true) : Response.fail(400, "添加失败");
    }

    /**
     * 更新游戏
     */
    @PostMapping("/update")
    @ResponseBody
    public Response<Boolean> updateGame(Game game) {
        boolean success = gameService.updateGame(game);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }

    /**
     * 删除游戏
     */
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Response<Boolean> deleteGame(@PathVariable Long id) {
        boolean success = gameService.deleteGame(id);
        return success ? Response.success(true) : Response.fail(400, "删除失败");
    }

    /**
     * 更新游戏状态
     */
    @PostMapping("/updateStatus")
    @ResponseBody
    public Response<Boolean> updateGameStatus(@RequestParam Long id, @RequestParam String status) {
        boolean success = gameService.updateGameStatus(id, status);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }

    /**
     * 根据类型获取游戏
     */
    @GetMapping("/byType")
    @ResponseBody
    public Response<List<Game>> getGamesByType(@RequestParam String type) {
        List<Game> games = gameService.getGamesByType(type);
        return Response.success(games);
    }
}