public class Poem {
    private String upperLine;
    private String lowerLine;
    private String author;
    private String difficulty;
    
    public Poem() {
    }
    
    public Poem(String upperLine, String lowerLine, String author, String difficulty) {
        this.upperLine = upperLine;
        this.lowerLine = lowerLine;
        this.author = author;
        this.difficulty = difficulty;
    }
    
    public String getUpperLine() {
        return upperLine;
    }
    
    public void setUpperLine(String upperLine) {
        this.upperLine = upperLine;
    }
    
    public String getLowerLine() {
        return lowerLine;
    }
    
    public void setLowerLine(String lowerLine) {
        this.lowerLine = lowerLine;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    public int getDifficultyLevel() {
        switch (difficulty) {
            case "简单":
                return 1;
            case "中等":
                return 2;
            case "困难":
                return 3;
            default:
                return 1;
        }
    }
    
    @Override
    public String toString() {
        return upperLine + "|" + lowerLine + "|" + author + "|" + difficulty;
    }
}
