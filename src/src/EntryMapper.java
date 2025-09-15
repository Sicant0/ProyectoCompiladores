import java.util.HashMap;

public class EntryMapper {
    private static final EntryMapper instance =  new EntryMapper();
    private final HashMap<Character, Integer> symbolMap;
    private EntryMapper(){
        symbolMap = new HashMap<>();
        symbolMap.put('%',2);
        symbolMap.put('/',4);
        symbolMap.put('*',5);
        symbolMap.put('+',6);
        symbolMap.put('-',7);
        symbolMap.put('=',8);
        symbolMap.put('<',9);
        symbolMap.put('>',10);
        symbolMap.put('!',11);
        symbolMap.put(':',12);
        symbolMap.put('&',13);
        symbolMap.put('@',14);
        symbolMap.put('.',15);
        symbolMap.put('_',16);
        symbolMap.put('(',17);
        symbolMap.put(')',18);
        symbolMap.put('{',19);
        symbolMap.put('}',20);
        symbolMap.put(';',21);
        symbolMap.put('$',26);
    }
    public static EntryMapper getInstance(){
        return instance;
    }

    public int getColumIndexFromChar(Character c) {
        int ret = symbolMap.getOrDefault(c, -1);
        if (ret == -1) {
            if (Character.isLowerCase(c)) {
                return 0;
            } else if (Character.isUpperCase(c)) {
                return 1;
            }else if (Character.isDigit(c)) {
                return 3;
            } else if(c == ' '){
                return 24;
            } else if(c == '\t'){
                return 23;
            } else if (c == '\n'){
                return 22;
            } else {
             return 26;
            }
        }
        return ret;
    }
}
