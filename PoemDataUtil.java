import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PoemDataUtil {
    private static final String POEMS_FILE = "poems.txt";
    private static final String LEADERBOARD_FILE = "leaderboard.txt";
    private static final String GAME_RECORDS_FILE = "game_records.txt";
    
    public static List<Poem> loadPoems() {
        List<Poem> poems = new ArrayList<>();
        File file = new File(POEMS_FILE);
        
        if (!file.exists()) {
            createSamplePoemsFile();
        }
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    Poem poem = new Poem();
                    poem.setUpperLine(parts[0].trim());
                    poem.setLowerLine(parts[1].trim());
                    poem.setAuthor(parts[2].trim());
                    poem.setDifficulty(parts[3].trim());
                    poems.add(poem);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return poems;
    }
    
    public static boolean savePoems(List<Poem> poems) {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(POEMS_FILE), "UTF-8"))) {
            writer.write("# 诗词题库格式：上句|下句|作者|难度（简单/中等/困难）");
            writer.newLine();
            writer.write("# 每行一首诗，用竖线分隔");
            writer.newLine();
            
            for (Poem poem : poems) {
                writer.write(poem.toString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private static void createSamplePoemsFile() {
        List<Poem> samplePoems = new ArrayList<>();
        samplePoems.add(new Poem("床前明月光", "疑是地上霜", "李白", "简单"));
        samplePoems.add(new Poem("举头望明月", "低头思故乡", "李白", "简单"));
        samplePoems.add(new Poem("春眠不觉晓", "处处闻啼鸟", "孟浩然", "简单"));
        samplePoems.add(new Poem("夜来风雨声", "花落知多少", "孟浩然", "简单"));
        samplePoems.add(new Poem("白日依山尽", "黄河入海流", "王之涣", "简单"));
        samplePoems.add(new Poem("欲穷千里目", "更上一层楼", "王之涣", "简单"));
        samplePoems.add(new Poem("离离原上草", "一岁一枯荣", "白居易", "简单"));
        samplePoems.add(new Poem("野火烧不尽", "春风吹又生", "白居易", "简单"));
        samplePoems.add(new Poem("千山鸟飞绝", "万径人踪灭", "柳宗元", "中等"));
        samplePoems.add(new Poem("孤舟蓑笠翁", "独钓寒江雪", "柳宗元", "中等"));
        samplePoems.add(new Poem("红豆生南国", "春来发几枝", "王维", "中等"));
        samplePoems.add(new Poem("愿君多采撷", "此物最相思", "王维", "中等"));
        samplePoems.add(new Poem("锄禾日当午", "汗滴禾下土", "李绅", "中等"));
        samplePoems.add(new Poem("谁知盘中餐", "粒粒皆辛苦", "李绅", "中等"));
        samplePoems.add(new Poem("日照香炉生紫烟", "遥看瀑布挂前川", "李白", "中等"));
        samplePoems.add(new Poem("飞流直下三千尺", "疑是银河落九天", "李白", "中等"));
        samplePoems.add(new Poem("两个黄鹂鸣翠柳", "一行白鹭上青天", "杜甫", "困难"));
        samplePoems.add(new Poem("窗含西岭千秋雪", "门泊东吴万里船", "杜甫", "困难"));
        samplePoems.add(new Poem("朝辞白帝彩云间", "千里江陵一日还", "李白", "困难"));
        samplePoems.add(new Poem("两岸猿声啼不住", "轻舟已过万重山", "李白", "困难"));
        samplePoems.add(new Poem("故人西辞黄鹤楼", "烟花三月下扬州", "李白", "困难"));
        samplePoems.add(new Poem("孤帆远影碧空尽", "唯见长江天际流", "李白", "困难"));
        
        savePoems(samplePoems);
    }
    
    public static List<String> loadLeaderboard() {
        List<String> leaderboard = new ArrayList<>();
        File file = new File(LEADERBOARD_FILE);
        
        if (!file.exists()) {
            return leaderboard;
        }
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    leaderboard.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return leaderboard;
    }
    
    public static boolean saveLeaderboard(List<String> leaderboard) {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(LEADERBOARD_FILE), "UTF-8"))) {
            for (String record : leaderboard) {
                writer.write(record);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean addToLeaderboard(String playerName, int score, int correctCount, int totalQuestions) {
        List<String> leaderboard = loadLeaderboard();
        String newRecord = playerName + "|" + score + "|" + correctCount + "|" + totalQuestions + "|" + 
                          System.currentTimeMillis();
        leaderboard.add(newRecord);
        
        leaderboard.sort((r1, r2) -> {
            String[] parts1 = r1.split("\\|");
            String[] parts2 = r2.split("\\|");
            int score1 = Integer.parseInt(parts1[1]);
            int score2 = Integer.parseInt(parts2[1]);
            
            if (score1 != score2) {
                return Integer.compare(score2, score1);
            }
            
            double accuracy1 = getAccuracyFromRecord(parts1);
            double accuracy2 = getAccuracyFromRecord(parts2);
            return Double.compare(accuracy2, accuracy1);
        });
        
        if (leaderboard.size() > 10) {
            leaderboard = leaderboard.subList(0, 10);
        }
        
        return saveLeaderboard(leaderboard);
    }
    
    private static double getAccuracyFromRecord(String[] parts) {
        int correctCount;
        int totalQuestions;
        
        if (parts.length >= 5) {
            correctCount = Integer.parseInt(parts[2]);
            totalQuestions = Integer.parseInt(parts[3]);
        } else if (parts.length >= 3) {
            totalQuestions = Integer.parseInt(parts[2]);
            correctCount = totalQuestions;
        } else {
            correctCount = 0;
            totalQuestions = 1;
        }
        
        return totalQuestions > 0 ? (double) correctCount / totalQuestions : 0;
    }
    
    public static int[] parseLeaderboardRecord(String record) {
        String[] parts = record.split("\\|");
        int[] result = new int[3];
        
        if (parts.length >= 5) {
            result[0] = Integer.parseInt(parts[1]);
            result[1] = Integer.parseInt(parts[2]);
            result[2] = Integer.parseInt(parts[3]);
        } else if (parts.length >= 3) {
            result[0] = Integer.parseInt(parts[1]);
            result[2] = Integer.parseInt(parts[2]);
            result[1] = result[2];
        } else {
            result[0] = 0;
            result[1] = 0;
            result[2] = 1;
        }
        
        return result;
    }
    
    public static boolean saveGameRecord(String playerName, int score, int correctCount, 
                                         int totalQuestions, String difficulty,
                                         List<Poem> wrongPoems) {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(GAME_RECORDS_FILE, true), "UTF-8"))) {
            writer.write("=== 游戏记录 ===");
            writer.newLine();
            writer.write("玩家: " + playerName);
            writer.newLine();
            writer.write("得分: " + score + "分");
            writer.newLine();
            writer.write("答对: " + correctCount + "/" + totalQuestions);
            writer.newLine();
            double accuracy = totalQuestions > 0 ? (double) correctCount / totalQuestions * 100 : 0;
            writer.write("正确率: " + String.format("%.1f%%", accuracy));
            writer.newLine();
            writer.write("难度: " + difficulty);
            writer.newLine();
            writer.write("时间: " + new java.util.Date());
            writer.newLine();
            
            if (!wrongPoems.isEmpty()) {
                writer.write("错题记录:");
                writer.newLine();
                for (Poem poem : wrongPoems) {
                    writer.write("  题目: " + poem.getUpperLine());
                    writer.newLine();
                    writer.write("  正确答案: " + poem.getLowerLine() + " (作者: " + poem.getAuthor() + ", 难度: " + poem.getDifficulty() + ")");
                    writer.newLine();
                }
            }
            writer.newLine();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
