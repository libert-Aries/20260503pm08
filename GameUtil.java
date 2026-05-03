import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameUtil {
    private static final Random random = new Random();
    
    public static List<Poem> filterByDifficulty(List<Poem> poems, String difficulty) {
        List<Poem> filtered = new ArrayList<>();
        
        if ("全部".equals(difficulty) || difficulty == null) {
            filtered.addAll(poems);
        } else {
            for (Poem poem : poems) {
                if (difficulty.equals(poem.getDifficulty())) {
                    filtered.add(poem);
                }
            }
        }
        
        return filtered;
    }
    
    public static List<Poem> selectRandomPoems(List<Poem> poems, int count) {
        List<Poem> shuffled = new ArrayList<>(poems);
        Collections.shuffle(shuffled);
        
        if (count <= 0 || count > shuffled.size()) {
            count = Math.min(shuffled.size(), 10);
        }
        
        return shuffled.subList(0, count);
    }
    
    public static Poem selectRandomPoem(List<Poem> poems) {
        if (poems == null || poems.isEmpty()) {
            return null;
        }
        
        int index = random.nextInt(poems.size());
        return poems.get(index);
    }
    
    public static boolean checkAnswer(String userAnswer, String correctAnswer) {
        if (userAnswer == null || correctAnswer == null) {
            return false;
        }
        
        String normalizedUser = normalizeAnswer(userAnswer);
        String normalizedCorrect = normalizeAnswer(correctAnswer);
        
        return normalizedUser.equals(normalizedCorrect);
    }
    
    private static String normalizeAnswer(String answer) {
        if (answer == null) {
            return "";
        }
        
        String normalized = answer.trim();
        
        normalized = fullWidthToHalfWidth(normalized);
        
        normalized = normalized.replaceAll("[\\s\\p{P}]", "");
        
        return normalized;
    }
    
    private static String fullWidthToHalfWidth(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        char[] charArray = input.toCharArray();
        for (int i = 0; i < charArray.length; i++) {
            if (charArray[i] == '\u3000') {
                charArray[i] = ' ';
            } else if (charArray[i] >= '\uFF01' && charArray[i] <= '\uFF5E') {
                charArray[i] = (char) (charArray[i] - 65248);
            }
        }
        return new String(charArray);
    }
    
    public static int calculateScore(boolean isCorrect, String difficulty) {
        int baseScore = 10;
        
        switch (difficulty) {
            case "简单":
                baseScore = 10;
                break;
            case "中等":
                baseScore = 20;
                break;
            case "困难":
                baseScore = 30;
                break;
        }
        
        return isCorrect ? baseScore : 0;
    }
    
    public static String getWrongAnswerMessage(String userAnswer, Poem poem) {
        StringBuilder message = new StringBuilder();
        message.append("回答错误！\n\n");
        message.append("您的答案: ").append(userAnswer).append("\n\n");
        message.append("正确答案: ").append(poem.getLowerLine()).append("\n\n");
        message.append("作者: ").append(poem.getAuthor()).append("\n");
        message.append("难度: ").append(poem.getDifficulty());
        
        return message.toString();
    }
    
    public static String getCorrectAnswerMessage(Poem poem) {
        StringBuilder message = new StringBuilder();
        message.append("回答正确！\n\n");
        message.append("完整诗句:\n");
        message.append(poem.getUpperLine()).append("\n");
        message.append(poem.getLowerLine()).append("\n\n");
        message.append("作者: ").append(poem.getAuthor()).append("\n");
        message.append("难度: ").append(poem.getDifficulty());
        
        return message.toString();
    }
    
    public static List<String> getAvailableDifficulties(List<Poem> poems) {
        List<String> difficulties = new ArrayList<>();
        difficulties.add("全部");
        
        for (Poem poem : poems) {
            if (!difficulties.contains(poem.getDifficulty())) {
                difficulties.add(poem.getDifficulty());
            }
        }
        
        return difficulties;
    }
}
