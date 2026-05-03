import java.util.ArrayList;
import java.util.List;

public class PoemService {
    private List<Poem> allPoems;
    private List<Poem> currentGamePoems;
    private int currentQuestionIndex;
    private int score;
    private List<Poem> wrongPoems;
    private String selectedDifficulty;
    private String playerName;
    private int totalQuestions;
    
    public PoemService() {
        allPoems = PoemDataUtil.loadPoems();
        selectedDifficulty = "全部";
        playerName = "玩家";
        wrongPoems = new ArrayList<>();
    }
    
    public void startNewGame(String difficulty, int questionCount) {
        this.selectedDifficulty = difficulty;
        this.totalQuestions = questionCount;
        this.score = 0;
        this.currentQuestionIndex = 0;
        this.wrongPoems = new ArrayList<>();
        
        List<Poem> filteredPoems = GameUtil.filterByDifficulty(allPoems, difficulty);
        this.currentGamePoems = GameUtil.selectRandomPoems(filteredPoems, questionCount);
    }
    
    public Poem getCurrentQuestion() {
        if (currentGamePoems == null || currentQuestionIndex >= currentGamePoems.size()) {
            return null;
        }
        return currentGamePoems.get(currentQuestionIndex);
    }
    
    public boolean submitAnswer(String userAnswer) {
        Poem currentPoem = getCurrentQuestion();
        if (currentPoem == null) {
            return false;
        }
        
        boolean isCorrect = GameUtil.checkAnswer(userAnswer, currentPoem.getLowerLine());
        
        if (isCorrect) {
            score += GameUtil.calculateScore(true, currentPoem.getDifficulty());
        } else {
            wrongPoems.add(currentPoem);
        }
        
        currentQuestionIndex++;
        return isCorrect;
    }
    
    public boolean hasMoreQuestions() {
        return currentGamePoems != null && currentQuestionIndex < currentGamePoems.size();
    }
    
    public void finishGame() {
        int correctCount = totalQuestions - wrongPoems.size();
        PoemDataUtil.addToLeaderboard(playerName, score, correctCount, totalQuestions);
        PoemDataUtil.saveGameRecord(playerName, score, correctCount, totalQuestions, 
                                     selectedDifficulty, wrongPoems);
    }
    
    public boolean addPoem(Poem poem) {
        if (poem == null || poem.getUpperLine() == null || poem.getLowerLine() == null) {
            return false;
        }
        
        allPoems.add(poem);
        return PoemDataUtil.savePoems(allPoems);
    }
    
    public boolean updatePoem(int index, Poem poem) {
        if (index < 0 || index >= allPoems.size() || poem == null) {
            return false;
        }
        
        allPoems.set(index, poem);
        return PoemDataUtil.savePoems(allPoems);
    }
    
    public boolean deletePoem(int index) {
        if (index < 0 || index >= allPoems.size()) {
            return false;
        }
        
        allPoems.remove(index);
        return PoemDataUtil.savePoems(allPoems);
    }
    
    public List<Poem> getAllPoems() {
        return new ArrayList<>(allPoems);
    }
    
    public List<String> getLeaderboard() {
        return PoemDataUtil.loadLeaderboard();
    }
    
    public int getScore() {
        return score;
    }
    
    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public String getSelectedDifficulty() {
        return selectedDifficulty;
    }
    
    public void setSelectedDifficulty(String selectedDifficulty) {
        this.selectedDifficulty = selectedDifficulty;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public List<Poem> getWrongPoems() {
        return new ArrayList<>(wrongPoems);
    }
    
    public List<String> getAvailableDifficulties() {
        return GameUtil.getAvailableDifficulties(allPoems);
    }
    
    public void refreshPoems() {
        allPoems = PoemDataUtil.loadPoems();
    }
}
