import java.util.Arrays;

public class RegisterManager {
    boolean[] registers =  new boolean[4];

    public RegisterManager(){
        Arrays.fill(registers, true);
    }

    //si no esta disponible, retorna null
    public String getAvailableRegister(){
        for(int i=0;i<registers.length;i++){
            if (registers[i]){
                registers[i] = false;
                return getRegisterName(i);
            }
        }
        return null;
    }

    public void freeRegister(String registerName){
        int registerNumber = getRegisterNumber(registerName);
        registers[registerNumber] = true;
    }

    private String getRegisterName(int position) {
        if (position == 0) {
            return "EBX";
        } else if (position == 1) {
            return "ECX";
        } else if (position == 2) {
            return "EAX";
        } else {
            return "EDX";
        }
    }

    private int getRegisterNumber(String registerName){
        if (registerName.equals("EBX")) {
            return 0;
        } else if (registerName.equals("ECX")) {
            return 1;
        } else if (registerName.equals("EAX")) {
            return 2;
        } else {
            return 3;
        }
    }
}
