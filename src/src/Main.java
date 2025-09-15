public class Main {
    public static void main(String[] args) {
        EntryMapper em = EntryMapper.getInstance();
        String str = "aL%&*()!@^{}_:;$<>=/2+.";
        for(int i = 0; i < str.length(); i++){
            Character c = str.charAt(i);
            System.out.println("El caracter " + c.toString() + " tiene asignado el indice: "+ em.getColumIndexFromChar(c));
        }
    }
}