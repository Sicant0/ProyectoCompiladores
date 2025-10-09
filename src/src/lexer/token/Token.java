package lexer.token;

public class Token {
    private int type;
    private String lexeme;
    private boolean valid;
    private int  numberLine;

    public Token(int type, String lexeme, boolean valid,  int numberLine) {
        this.type = type;
        this.lexeme = lexeme;
        this.valid = valid;
        this.numberLine = numberLine;
    }

    public int getType() {
        return type;
    }

    public String getLexeme() {
        return lexeme;
    }

    public boolean isValid() {
        return valid;
    }

    public int getNumberLine() {
        return numberLine;
    }
}
