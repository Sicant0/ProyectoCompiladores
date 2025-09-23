package Token;

public class Token {
    private int type;
    private String lexeme;
    private boolean valid;

    public Token(int type, String lexeme) {
        this.type = type;
        this.lexeme = lexeme;
    }

    public Token(int type, String lexeme, boolean valid) {
        this.type = type;
        this.lexeme = lexeme;
        this.valid = valid;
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
}
